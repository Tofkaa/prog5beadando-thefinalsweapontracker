package hu.mik.pte.prog5.finalstracker.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import hu.mik.pte.prog5.finalstracker.dto.EquipmentDto;
import hu.mik.pte.prog5.finalstracker.dto.EquipmentRequest;
import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.GadgetStats;
import hu.mik.pte.prog5.finalstracker.model.WeaponStats;
import hu.mik.pte.prog5.finalstracker.repository.EquipmentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class ArenyzeImportService {
    private static final String SOURCE = "Arenyze";
    private final ArenyzeClient client;
    private final EquipmentRepository equipment;
    private final CatalogAdminService admin;

    public ArenyzeImportService(ArenyzeClient client, EquipmentRepository equipment, CatalogAdminService admin) {
        this.client = client;
        this.equipment = equipment;
        this.admin = admin;
    }

    @Transactional(readOnly = true)
    public Preview preview() {
        List<Equipment> existing = equipment.findAllByOrderByTypeAscNameAsc();
        List<Change> changes = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        for (EquipmentType type : EquipmentType.values()) {
            collect(type, client.items(type), existing, changes, skipped);
        }
        return new Preview(UUID.randomUUID(), changes, skipped);
    }

    @Transactional
    public void apply(Preview preview) {
        try {
            for (Change change : preview.changes()) {
                EquipmentRequest request = change.request();
                if (change.before() == null) {
                    Equipment item = newEquipment(request);
                    item.linkArenyze(change.key());
                    equipment.save(item);
                } else {
                    Equipment item = equipment.findByIdForUpdate(change.before().id()).orElseThrow(this::stalePreview);
                    if (!change.before().equals(EquipmentDto.from(item))) {
                        throw stalePreview();
                    }
                    item.edit(request.name(), request.category(), request.contestantClasses(), request.weaponStats(),
                            request.gadgetStats(), request.source(), request.patchVersion());
                    item.linkArenyze(change.key());
                }
            }
            equipment.flush();
        } catch (DataIntegrityViolationException _) {
            throw stalePreview();
        }
    }

    private void collect(EquipmentType type, List<ArenyzeClient.Item> items, List<Equipment> existing,
                         List<Change> changes, List<String> skipped) {
        var seen = new SeenItems(new HashSet<>(), new HashSet<>(), new HashSet<>());
        for (ArenyzeClient.Item item : items) {
            try {
                Change change = collectChange(type, item, existing, seen);
                if (change != null) {
                    changes.add(change);
                }
            } catch (ArithmeticException _) {
                skipped.add(label(item) + ": a stat cannot be represented without rounding");
            } catch (ResponseStatusException exception) {
                skipped.add(label(item) + ": " + exception.getReason());
            } catch (IllegalArgumentException exception) {
                skipped.add(label(item) + ": " + exception.getMessage());
            }
        }
    }

    private Change collectChange(EquipmentType type, ArenyzeClient.Item item, List<Equipment> existing, SeenItems seen) {
        EquipmentRequest request = toRequest(type, item);
        String key = type + ":" + item.slug().strip();
        if (!seen.keys().add(key) || !seen.names().add(request.name().toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("duplicate Arenyze item");
        }

        Equipment current = match(existing, key, request);
        if (current != null && !seen.matchedIds().add(current.getId())) {
            throw new IllegalArgumentException("catalog row already matched by another item");
        }
        if (current != null && key.equals(current.getArenyzeKey()) && request.equals(values(current))) {
            return null;
        }
        EquipmentDto before = current == null ? null : EquipmentDto.from(current);
        return new Change(before, EquipmentDto.from(newEquipment(request)), key, request);
    }

    private Equipment match(List<Equipment> existing, String key, EquipmentRequest request) {
        Equipment linked = existing.stream().filter(item -> key.equals(item.getArenyzeKey())).findFirst().orElse(null);
        String seedKey = request.type() + ":" + request.name();
        List<Equipment> sameName = existing.stream().filter(item -> item.getType() == request.type())
                .filter(item -> request.name().equalsIgnoreCase(item.getName()) || seedKey.equals(item.getSeedKey()))
                .toList();
        if (sameName.size() > 1 || (linked != null && !sameName.isEmpty() && !sameName.getFirst().equals(linked))) {
            throw new IllegalArgumentException("conflicting local names");
        }
        Equipment current = linked;
        if (current == null && !sameName.isEmpty()) {
            current = sameName.getFirst();
        }
        if (current == null) {
            return null;
        }
        ensureImportable(current, linked != null);
        return current;
    }

    private void ensureImportable(Equipment current, boolean linked) {
        if (current.isArchived() || (!linked
                && (current.getArenyzeKey() != null || !"Demo data".equals(current.getSource())))) {
            throw new IllegalArgumentException("matched a local or archived item");
        }
        if (current.getPatchVersion() != null || (linked && !SOURCE.equals(current.getSource()))) {
            throw new IllegalArgumentException("has locally reviewed stats");
        }
    }

    private EquipmentRequest toRequest(EquipmentType type, ArenyzeClient.Item item) {
        if (item == null || item.slug() == null || item.slug().isBlank() || item.slug().strip().length() > 240
                || !type.name().equalsIgnoreCase(item.kind())) {
            throw new IllegalArgumentException("invalid Arenyze item identifier");
        }
        Set<ContestantClass> classes = contestantClasses(item);
        String fallbackCategory = type == EquipmentType.SPECIALIZATION ? "Specializations" : "Uncategorized";
        String category = item.category() == null || item.category().isBlank() ? fallbackCategory : item.category();
        ArenyzeClient.Stats stats = item.stats();
        WeaponStats weapon = type == EquipmentType.WEAPON && stats != null ? weaponStats(stats) : null;
        GadgetStats gadget = type != EquipmentType.WEAPON && stats != null ? gadgetStats(stats) : null;
        return admin.validate(new EquipmentRequest(type, item.name(), category, classes,
                SOURCE, null, weapon, gadget), false);
    }

    private Set<ContestantClass> contestantClasses(ArenyzeClient.Item item) {
        Set<ContestantClass> classes = EnumSet.noneOf(ContestantClass.class);
        List<String> builds = item.builds();
        if (builds == null || builds.isEmpty()) {
            builds = item.build() == null ? List.of() : List.of(item.build());
        }
        for (String build : builds) {
            if (build == null) {
                continue;
            }
            switch (build.strip().toUpperCase(Locale.ROOT)) {
                case "LIGHT" -> classes.add(ContestantClass.LIGHT);
                case "MEDIUM" -> classes.add(ContestantClass.MEDIUM);
                case "HEAVY" -> classes.add(ContestantClass.HEAVY);
                case "ALL", "ALL BUILDS", "ALL CLASSES" -> classes.addAll(EnumSet.allOf(ContestantClass.class));
                default -> throw new IllegalArgumentException("unknown contestant class");
            }
        }
        return classes;
    }

    private WeaponStats weaponStats(ArenyzeClient.Stats stats) {
        BigDecimal start = stats.falloffMin();
        BigDecimal end = stats.falloffMax();
        BigDecimal multiplier = stats.falloffMultiplier();
        boolean hasCurve = stats.bodyDamage() != null && start != null && end != null && end.compareTo(start) > 0
                && multiplier != null;
        if (stats.bodyDamage() == null && stats.magSize() == null && stats.reloadFull() == null
                && stats.headshotDamage() == null && stats.rpm() == null) {
            return null;
        }
        return new WeaponStats(decimal(stats.bodyDamage()), integer(stats.magSize()), decimal(stats.reloadFull()),
                decimal(stats.headshotDamage()), integer(stats.rpm()), hasCurve ? decimal(start) : null,
                hasCurve ? decimal(end) : null, hasCurve ? decimal(multiplier) : null);
    }

    private GadgetStats gadgetStats(ArenyzeClient.Stats stats) {
        if (stats.uses() == null && stats.cooldown() == null && stats.duration() == null
                && stats.ammo() == null && stats.damage() == null && stats.health() == null) {
            return null;
        }
        return new GadgetStats(integer(stats.uses()), decimal(stats.cooldown()), decimal(stats.duration()),
                integer(stats.ammo()), decimal(stats.damage()), decimal(stats.health()));
    }

    private Equipment newEquipment(EquipmentRequest request) {
        return Equipment.create(request.type(), request.name(), request.category(), request.contestantClasses(),
                request.weaponStats(), request.gadgetStats(), request.source(), request.patchVersion());
    }

    private EquipmentRequest values(Equipment item) {
        return new EquipmentRequest(item.getType(), item.getName(), item.getCategory(), item.getContestantClasses(),
                item.getSource(), item.getPatchVersion(), item.getWeaponStats(), item.getGadgetStats());
    }

    private BigDecimal decimal(BigDecimal value) {
        return value == null ? null : value.setScale(2, RoundingMode.UNNECESSARY);
    }

    private Integer integer(BigDecimal value) {
        return value == null ? null : value.intValueExact();
    }

    private String label(ArenyzeClient.Item item) {
        return item == null ? "Unnamed item" : Objects.toString(item.name(), "Unnamed item");
    }

    private ResponseStatusException stalePreview() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "The catalog changed. Load a new Arenyze preview.");
    }

    private record SeenItems(Set<String> keys, Set<String> names, Set<Long> matchedIds) {}

    public record Preview(UUID id, List<Change> changes, List<String> skipped) {}

    public record Change(EquipmentDto before, EquipmentDto after, @JsonIgnore String key,
                         @JsonIgnore EquipmentRequest request) {}
}

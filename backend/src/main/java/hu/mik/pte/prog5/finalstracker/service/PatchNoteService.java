package hu.mik.pte.prog5.finalstracker.service;

import hu.mik.pte.prog5.finalstracker.dto.PatchNoteDto;
import hu.mik.pte.prog5.finalstracker.dto.PatchNoteDto.ChangeEdit;
import hu.mik.pte.prog5.finalstracker.dto.PatchNoteDto.Edit;
import hu.mik.pte.prog5.finalstracker.dto.PatchNoteDto.StatEdit;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.PatchChange;
import hu.mik.pte.prog5.finalstracker.model.PatchChange.StatChange;
import hu.mik.pte.prog5.finalstracker.model.PatchNote;
import hu.mik.pte.prog5.finalstracker.repository.EquipmentRepository;
import hu.mik.pte.prog5.finalstracker.repository.PatchNoteRepository;
import jakarta.persistence.EntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class PatchNoteService {
    private static final Pattern VERSION = Pattern.compile("[0-9]{1,6}\\.[0-9]{1,6}\\.[0-9]{1,6}");
    private final PatchNoteRepository patches;
    private final EquipmentRepository equipment;
    private final CatalogAdminService catalog;
    private final EntityManager entityManager;

    public PatchNoteService(PatchNoteRepository patches, EquipmentRepository equipment, CatalogAdminService catalog,
                            EntityManager entityManager) {
        this.patches = patches;
        this.equipment = equipment;
        this.catalog = catalog;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<PatchNoteDto> list() {
        var itemsByName = itemsByName();
        return patches.findAllByOrderByReleaseDateDesc().stream()
                .sorted(Comparator.comparing(PatchNote::getReleaseDate)
                        .thenComparing(PatchNote::getVersion, PatchNoteService::compareVersions).reversed())
                .map(patch -> toDto(patch, itemsByName))
                .toList();
    }

    public PatchNoteDto create(Edit edit) {
        String version = required(edit.version(), 24, "Version");
        if (!VERSION.matcher(version).matches() || Arrays.stream(version.split("\\."))
                .anyMatch(part -> part.length() > 1 && part.startsWith("0"))) {
            throw invalid("Use a version like 12.7.0.");
        }
        if (patches.existsById(version)) {
            throw conflict("That patch version already exists.");
        }

        var patch = new PatchNote(version, requiredDate(edit.date()), sourceUrl(edit.url()),
                required(edit.summary(), 4000, "Patch summary"));
        applyChanges(patch, edit.changes());
        try {
            entityManager.persist(patch);
            patches.flush();
            return toDto(patch, itemsByName());
        } catch (DataIntegrityViolationException _) {
            throw conflict("The patch could not be saved because its version already exists.");
        }
    }

    public PatchNoteDto update(String version, Edit edit) {
        var patch = patches.findForUpdate(version)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patch not found."));
        if (!Objects.equals(edit.revision(), patch.getRevision())) {
            throw conflict("This patch changed. Reopen it before saving.");
        }
        if (!version.equals(edit.version())) {
            throw invalid("The version of a saved patch cannot be changed.");
        }

        patch.edit(requiredDate(edit.date()), sourceUrl(edit.url()), required(edit.summary(), 4000, "Patch summary"));
        applyChanges(patch, edit.changes());
        patches.flush();
        return toDto(patch, itemsByName());
    }

    private void applyChanges(PatchNote patch, List<ChangeEdit> edits) {
        if (edits == null || edits.stream().anyMatch(Objects::isNull)) {
            throw invalid("Provide a list of equipment changes.");
        }
        var previous = patch.getChanges().stream().collect(Collectors.toMap(PatchChange::getId, Function.identity()));
        var targets = new HashMap<Long, Equipment>();
        edits.stream().map(ChangeEdit::equipmentId).filter(Objects::nonNull).distinct().sorted().forEach(id ->
                targets.put(id, equipment.findByIdForUpdate(id)
                        .orElseThrow(() -> invalid("Choose an existing equipment item."))));

        var changes = new ArrayList<PatchChange>();
        var pending = new HashMap<Long, PendingStats>();
        var directions = new HashSet<ChangeKey>();
        for (ChangeEdit edit : edits) {
            Equipment item = targets.get(edit.equipmentId());
            PatchChange change = prepareChange(edit, item, previous, directions);
            applyStats(patch.getVersion(), item, change, edit, pending);
            changes.add(change);
        }

        if (previous.values().stream().anyMatch(change -> !change.getStats().isEmpty())) {
            throw invalid("A change with saved stats must remain in the patch history.");
        }
        pending.values().stream().filter(stats -> stats.modified).forEach(stats -> updateEquipment(patch, stats));
        patch.replaceChanges(changes);
    }

    private PatchChange prepareChange(ChangeEdit edit, Equipment item, Map<Long, PatchChange> previous,
                                      Set<ChangeKey> directions) {
        PatchChange change = edit.id() == null ? null : previous.remove(edit.id());
        if (edit.id() != null && change == null) {
            throw invalid("An equipment change does not belong to this patch or appears twice.");
        }
        if (item == null && (change == null || change.getEquipment() != null)) {
            throw invalid("Choose an equipment item for each change.");
        }
        String summary = required(edit.summary(), 2000, "Change summary");
        if (edit.direction() == null) {
            throw invalid("Choose Buff or Nerf for each change.");
        }
        if (change == null) {
            change = new PatchChange(item.getType(), item.getName(), edit.direction(), summary);
        }
        var key = item == null
                ? new ChangeKey(change.getItemType(), change.getItemName().toLowerCase(Locale.ROOT), edit.direction())
                : new ChangeKey(item.getType(), item.getName().toLowerCase(Locale.ROOT), edit.direction());
        if (!directions.add(key)) {
            throw invalid("An item can have one buff and one nerf per patch.");
        }
        linkChange(change, item);
        change.describe(edit.direction(), summary);
        return change;
    }

    private void linkChange(PatchChange change, Equipment item) {
        if (item == null) {
            return;
        }
        if (!change.getStats().isEmpty() && !Objects.equals(change.getEquipment().getId(), item.getId())) {
            throw invalid("A change with saved stats must stay linked to its original item.");
        }
        change.link(item);
    }

    private void applyStats(String version, Equipment item, PatchChange change, ChangeEdit edit,
                            Map<Long, PendingStats> pending) {
        if (edit.stats() == null || edit.stats().stream().anyMatch(Objects::isNull)) {
            throw invalid("Provide a list of stat edits.");
        }
        if (edit.stats().isEmpty() && change.getStats().isEmpty()) {
            return;
        }
        if (item == null) {
            throw invalid("Link an equipment item before editing stats.");
        }

        var stats = pending.computeIfAbsent(item.getId(), ignored -> new PendingStats(item));
        var previous = change.getStats().stream().collect(Collectors.toMap(StatChange::field, Function.identity()));
        var history = new ArrayList<StatChange>();
        for (var entry : edit.stats()) {
            String field = entry.field();
            if (!stats.values.containsKey(field) || !stats.fields.add(field)) {
                throw invalid("Each stat must belong to the item and can be edited only once per patch.");
            }
            var recorded = previous.remove(field);
            var statChange = recordStatEdit(version, stats, entry, recorded);
            if (statChange != null) {
                history.add(statChange);
            }
        }
        if (!previous.isEmpty()) {
            throw invalid("Keep existing stat entries when editing a patch.");
        }
        change.replaceStats(history);
    }

    private StatChange recordStatEdit(String version, PendingStats stats, StatEdit edit, StatChange recorded) {
        if (recorded != null && sameValue(recorded.after(), edit.value())) {
            return recorded;
        }
        var current = stats.values.get(edit.field());
        if (!sameValue(current, edit.expected()) || (recorded != null && !sameValue(current, recorded.after()))) {
            throw conflict("Catalog stats changed for " + stats.item.getName() + ". Reopen the editor before saving.");
        }
        if (sameValue(current, edit.value())) {
            return null;
        }
        ensureStatsEditable(version, stats.item);
        stats.values.put(edit.field(), edit.value());
        stats.modified = true;
        return new StatChange(edit.field(), recorded == null ? current : recorded.before(), edit.value());
    }

    private void ensureStatsEditable(String version, Equipment item) {
        if (item.isArchived()) {
            throw invalid("Archived equipment can be linked for history. Its stats cannot be updated.");
        }
        String currentVersion = item.getPatchVersion();
        if (currentVersion != null && VERSION.matcher(currentVersion).matches()
                && compareVersions(currentVersion, version) > 0) {
            throw conflict(item.getName() + " already has stats from a newer patch.");
        }
    }

    private void updateEquipment(PatchNote patch, PendingStats stats) {
        var item = stats.item;
        try {
            var request = PatchStats.request(item, stats.values, patch.getVersion());
            catalog.validateStats(item.getType(), request.weaponStats(), request.gadgetStats());
            item.updateVerifiedStats(request.weaponStats(), request.gadgetStats(), request.source(), request.patchVersion());
        } catch (ArithmeticException _) {
            throw invalid("Ammo, charges, magazine size and fire rate must be whole numbers.");
        }
    }

    private Map<ItemName, Equipment> itemsByName() {
        return equipment.findAllByOrderByTypeAscNameAsc().stream().collect(Collectors.toMap(
                item -> new ItemName(item.getType(), item.getName().toLowerCase(Locale.ROOT)),
                Function.identity(), (first, second) -> first));
    }

    private PatchNoteDto toDto(PatchNote patch, Map<ItemName, Equipment> itemsByName) {
        var changes = patch.getChanges().stream().map(change -> {
            Equipment linked = change.getEquipment();
            if (linked == null) {
                linked = itemsByName.get(new ItemName(change.getItemType(), change.getItemName().toLowerCase(Locale.ROOT)));
            }
            return new PatchNoteDto.Change(change.getId(), linked == null ? null : linked.getId(),
                    change.getItemType(), linked == null ? change.getItemName() : linked.getName(),
                    change.getDirection(), change.getSummary(), change.getStats());
        }).toList();
        return new PatchNoteDto(patch.getVersion(), patch.getReleaseDate(), patch.getUrl(), patch.getSummary(),
                patch.getRevision(), changes);
    }

    private static boolean sameValue(BigDecimal first, BigDecimal second) {
        return first == null ? second == null : second != null && first.compareTo(second) == 0;
    }

    private static int compareVersions(String first, String second) {
        var left = first.split("\\.");
        var right = second.split("\\.");
        for (int i = 0; i < 3; i++) {
            int order = Integer.compare(Integer.parseInt(left[i]), Integer.parseInt(right[i]));
            if (order != 0) {
                return order;
            }
        }
        return 0;
    }

    private LocalDate requiredDate(LocalDate value) {
        if (value == null || value.getYear() < 2000 || value.getYear() > 9999) {
            throw invalid("Enter a valid patch date.");
        }
        return value;
    }

    private String sourceUrl(String value) {
        String url = required(value, 500, "Official Embark link");
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException _) {
            throw invalid("Enter a valid official Embark patch link.");
        }
        String host = uri.getHost();
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getRawUserInfo() != null || uri.getPort() != -1
                || !("www.reachthefinals.com".equalsIgnoreCase(host) || "reachthefinals.com".equalsIgnoreCase(host))
                || !uri.getRawPath().matches("/patchnotes/[A-Za-z0-9-]+/?")) {
            throw invalid("Use the HTTPS link to an individual patch on reachthefinals.com.");
        }
        return url;
    }

    private String required(String value, int maxLength, String label) {
        if (value == null || value.isBlank() || value.strip().length() > maxLength) {
            throw invalid(label + " must contain 1–" + maxLength + " characters.");
        }
        return value.strip();
    }

    private ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private record ItemName(EquipmentType type, String name) {}
    private record ChangeKey(EquipmentType type, String name, PatchChange.Direction direction) {}

    private static class PendingStats {
        final Equipment item;
        final Map<String, BigDecimal> values;
        final Set<String> fields = new HashSet<>();
        boolean modified;

        PendingStats(Equipment item) {
            this.item = item;
            this.values = PatchStats.values(item);
        }
    }
}

package hu.mik.pte.prog5.finalstracker.service;

import hu.mik.pte.prog5.finalstracker.dto.EquipmentDto;
import hu.mik.pte.prog5.finalstracker.dto.EquipmentRequest;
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
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Service
@Transactional
public class CatalogAdminService {
    private final EquipmentRepository equipment;

    public CatalogAdminService(EquipmentRepository equipment) {
        this.equipment = equipment;
    }

    @Transactional(readOnly = true)
    public List<EquipmentDto> list() {
        return equipment.findAllByOrderByTypeAscNameAsc().stream().map(EquipmentDto::from).toList();
    }

    public EquipmentDto create(EquipmentRequest request) {
        return persist(newEquipment(validate(request, true)));
    }

    static Equipment newEquipment(EquipmentRequest values) {
        return switch (values.type()) {
            case WEAPON -> Equipment.weapon(values.name(), values.category(), values.contestantClasses(),
                    values.weaponStats(), values.source(), values.patchVersion());
            case GADGET -> Equipment.gadget(values.name(), values.category(), values.contestantClasses(),
                    values.gadgetStats(), values.source(), values.patchVersion());
            case SPECIALIZATION -> Equipment.specialization(values.name(), values.category(), values.contestantClasses(),
                    values.gadgetStats(), values.source(), values.patchVersion());
        };
    }

    public EquipmentDto update(long id, EquipmentRequest request) {
        Equipment item = find(id);
        EquipmentRequest values = validate(request, true);
        if (item.getType() != values.type()) {
            throw invalid("The equipment type cannot be changed.");
        }
        item.edit(values.name(), values.category(), values.contestantClasses(), values.weaponStats(),
                values.gadgetStats(), values.source(), values.patchVersion());
        return persist(item);
    }

    public void archive(long id) {
        find(id).archive();
    }

    private EquipmentDto persist(Equipment item) {
        try {
            return EquipmentDto.from(equipment.saveAndFlush(item));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An item of this type already has that name.");
        }
    }

    private Equipment find(long id) {
        return equipment.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment item not found."));
    }

    EquipmentRequest validate(EquipmentRequest request, boolean requirePatch) {
        if (request.type() == null || request.contestantClasses() == null || request.contestantClasses().isEmpty()
                || request.contestantClasses().stream().anyMatch(Objects::isNull)) {
            throw invalid("Choose an equipment type and at least one class.");
        }
        validateStats(request.type(), request.weaponStats(), request.gadgetStats());
        return new EquipmentRequest(request.type(), required(request.name(), "Name"),
                required(request.category(), "Category"), request.contestantClasses(),
                required(request.source(), "Source"),
                requirePatch || request.patchVersion() != null ? required(request.patchVersion(), "Game patch") : null,
                request.weaponStats(), request.gadgetStats());
    }

    void validateStats(EquipmentType type, WeaponStats weapon, GadgetStats gadget) {
        if (type == EquipmentType.WEAPON && gadget != null || type != EquipmentType.WEAPON && weapon != null) {
            throw invalid("Stats must match the equipment type.");
        }
        validateWeaponStats(weapon);
        validateGadgetStats(gadget);
    }

    private void validateWeaponStats(WeaponStats stats) {
        if (stats == null) {
            return;
        }
        integers(stats.magazineSize(), stats.fireRateRpm());
        decimals(stats.bodyDamage(), stats.headshotDamage(), stats.reloadSeconds(), stats.falloffStartMeters(),
                stats.falloffEndMeters(), stats.minimumDamageMultiplier());
        BigDecimal start = stats.falloffStartMeters();
        BigDecimal end = stats.falloffEndMeters();
        BigDecimal multiplier = stats.minimumDamageMultiplier();
        if ((start != null || end != null || multiplier != null)
                && (stats.bodyDamage() == null || start == null || end == null || end.compareTo(start) <= 0
                    || multiplier == null || multiplier.compareTo(BigDecimal.ONE) > 0)) {
            throw invalid("Falloff requires body damage, increasing distances and a multiplier from 0 to 1.");
        }
    }

    private void validateGadgetStats(GadgetStats stats) {
        if (stats != null) {
            integers(stats.charges(), stats.gadgetAmmo());
            decimals(stats.cooldownSeconds(), stats.durationSeconds(), stats.gadgetDamage(), stats.gadgetHealth());
        }
    }

    private void integers(Integer... values) {
        if (Stream.of(values).filter(Objects::nonNull).anyMatch(value -> value < 0)) {
            throw invalid("Stat values must be non-negative.");
        }
    }

    private void decimals(BigDecimal... values) {
        if (Stream.of(values).filter(Objects::nonNull).anyMatch(value -> value.signum() < 0
                || value.compareTo(BigDecimal.valueOf(1_000_000)) > 0 || value.stripTrailingZeros().scale() > 2)) {
            throw invalid("Decimal stats must be between 0 and 1,000,000 with up to two decimals.");
        }
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank() || value.strip().length() > 255) {
            throw invalid(field + " must contain 1–255 characters.");
        }
        return value.strip();
    }

    private ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}

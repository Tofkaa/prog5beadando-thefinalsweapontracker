package hu.mik.pte.prog5.finalstracker.service;

import hu.mik.pte.prog5.finalstracker.dto.EquipmentRequest;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.GadgetStats;
import hu.mik.pte.prog5.finalstracker.model.WeaponStats;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

final class PatchStats {
    private static final WeaponStats EMPTY_WEAPON = new WeaponStats(null, null, null, null, null, null, null, null);
    private static final GadgetStats EMPTY_GADGET = new GadgetStats(null, null, null);

    private PatchStats() {}

    static Map<String, BigDecimal> values(Equipment item) {
        var values = new LinkedHashMap<String, BigDecimal>();
        if (item.getType() == EquipmentType.WEAPON) {
            var stats = Objects.requireNonNullElse(item.getWeaponStats(), EMPTY_WEAPON);
            values.put("bodyDamage", stats.bodyDamage());
            values.put("magazineSize", decimal(stats.magazineSize()));
            values.put("reloadSeconds", stats.reloadSeconds());
            values.put("headshotDamage", stats.headshotDamage());
            values.put("fireRateRpm", decimal(stats.fireRateRpm()));
            values.put("falloffStartMeters", stats.falloffStartMeters());
            values.put("falloffEndMeters", stats.falloffEndMeters());
            values.put("minimumDamageMultiplier", stats.minimumDamageMultiplier());
        } else {
            var stats = Objects.requireNonNullElse(item.getGadgetStats(), EMPTY_GADGET);
            values.put("charges", decimal(stats.charges()));
            values.put("cooldownSeconds", stats.cooldownSeconds());
            values.put("durationSeconds", stats.durationSeconds());
            values.put("gadgetAmmo", decimal(stats.gadgetAmmo()));
            values.put("gadgetDamage", stats.gadgetDamage());
            values.put("gadgetHealth", stats.gadgetHealth());
        }
        return values;
    }

    static EquipmentRequest request(Equipment item, Map<String, BigDecimal> values, String version) {
        WeaponStats weapon = null;
        GadgetStats gadget = null;
        if (item.getType() == EquipmentType.WEAPON) {
            weapon = new WeaponStats(values.get("bodyDamage"), integer(values, "magazineSize"),
                    values.get("reloadSeconds"), values.get("headshotDamage"), integer(values, "fireRateRpm"),
                    values.get("falloffStartMeters"), values.get("falloffEndMeters"), values.get("minimumDamageMultiplier"));
        } else {
            gadget = new GadgetStats(integer(values, "charges"), values.get("cooldownSeconds"),
                    values.get("durationSeconds"), integer(values, "gadgetAmmo"), values.get("gadgetDamage"),
                    values.get("gadgetHealth"));
        }
        return new EquipmentRequest(item.getType(), item.getName(), item.getCategory(), item.getContestantClasses(),
                "Embark", version, weapon, gadget);
    }

    private static BigDecimal decimal(Integer value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }

    private static Integer integer(Map<String, BigDecimal> values, String field) {
        BigDecimal value = values.get(field);
        return value == null ? null : value.intValueExact();
    }
}

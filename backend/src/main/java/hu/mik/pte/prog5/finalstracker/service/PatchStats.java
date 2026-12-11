package hu.mik.pte.prog5.finalstracker.service;

import hu.mik.pte.prog5.finalstracker.dto.EquipmentRequest;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.GadgetStats;
import hu.mik.pte.prog5.finalstracker.model.WeaponStats;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

final class PatchStats {
    private PatchStats() {}

    static Map<String, BigDecimal> values(Equipment item) {
        var values = new LinkedHashMap<String, BigDecimal>();
        if (item.getType() == EquipmentType.WEAPON) {
            var stats = item.getWeaponStats();
            values.put("bodyDamage", stats == null ? null : stats.bodyDamage());
            values.put("magazineSize", stats == null ? null : decimal(stats.magazineSize()));
            values.put("reloadSeconds", stats == null ? null : stats.reloadSeconds());
            values.put("headshotDamage", stats == null ? null : stats.headshotDamage());
            values.put("fireRateRpm", stats == null ? null : decimal(stats.fireRateRpm()));
            values.put("falloffStartMeters", stats == null ? null : stats.falloffStartMeters());
            values.put("falloffEndMeters", stats == null ? null : stats.falloffEndMeters());
            values.put("minimumDamageMultiplier", stats == null ? null : stats.minimumDamageMultiplier());
        } else {
            var stats = item.getGadgetStats();
            values.put("charges", stats == null ? null : decimal(stats.charges()));
            values.put("cooldownSeconds", stats == null ? null : stats.cooldownSeconds());
            values.put("durationSeconds", stats == null ? null : stats.durationSeconds());
            values.put("gadgetAmmo", stats == null ? null : decimal(stats.gadgetAmmo()));
            values.put("gadgetDamage", stats == null ? null : stats.gadgetDamage());
            values.put("gadgetHealth", stats == null ? null : stats.gadgetHealth());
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

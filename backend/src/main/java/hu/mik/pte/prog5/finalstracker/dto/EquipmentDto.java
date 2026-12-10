package hu.mik.pte.prog5.finalstracker.dto;

import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.GadgetStats;
import hu.mik.pte.prog5.finalstracker.model.WeaponStats;

import java.math.BigDecimal;
import java.util.List;

public record EquipmentDto(Long id, String name, EquipmentType type, String category, List<ContestantClass> contestantClasses,
                           BigDecimal bodyDamage, Integer magazineSize, BigDecimal reloadSeconds,
                           BigDecimal headshotDamage, Integer fireRateRpm,
                           BigDecimal falloffStartMeters, BigDecimal falloffEndMeters, BigDecimal minimumDamageMultiplier,
                           Integer charges, BigDecimal cooldownSeconds, BigDecimal durationSeconds,
                           Integer gadgetAmmo, BigDecimal gadgetDamage, BigDecimal gadgetHealth,
                           String source, String patchVersion, boolean archived) {

    public static EquipmentDto from(Equipment equipment) {
        WeaponStats weaponStats = equipment.getWeaponStats();
        GadgetStats gadgetStats = equipment.getGadgetStats();
        return new EquipmentDto(equipment.getId(), equipment.getName(), equipment.getType(), equipment.getCategory(),
                equipment.getContestantClasses().stream().sorted().toList(),
                weaponStats == null ? null : weaponStats.bodyDamage(),
                weaponStats == null ? null : weaponStats.magazineSize(),
                weaponStats == null ? null : weaponStats.reloadSeconds(),
                weaponStats == null ? null : weaponStats.headshotDamage(),
                weaponStats == null ? null : weaponStats.fireRateRpm(),
                weaponStats == null ? null : weaponStats.falloffStartMeters(),
                weaponStats == null ? null : weaponStats.falloffEndMeters(),
                weaponStats == null ? null : weaponStats.minimumDamageMultiplier(),
                gadgetStats == null ? null : gadgetStats.charges(),
                gadgetStats == null ? null : gadgetStats.cooldownSeconds(),
                gadgetStats == null ? null : gadgetStats.durationSeconds(),
                gadgetStats == null ? null : gadgetStats.gadgetAmmo(),
                gadgetStats == null ? null : gadgetStats.gadgetDamage(),
                gadgetStats == null ? null : gadgetStats.gadgetHealth(),
                equipment.getSource(), equipment.getPatchVersion(), equipment.isArchived());
    }
}

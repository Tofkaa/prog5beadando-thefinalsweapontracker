package hu.mik.pte.prog5.finalstracker.dto;

import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.WeaponStats;

import java.math.BigDecimal;
import java.util.List;

public record EquipmentDto(Long id, String name, EquipmentType type, List<ContestantClass> contestantClasses,
                           Integer bodyDamage, Integer magazineSize, BigDecimal reloadSeconds,
                           String source, String patchVersion) {

    public static EquipmentDto from(Equipment equipment) {
        WeaponStats stats = equipment.getWeaponStats();
        return new EquipmentDto(equipment.getId(), equipment.getName(), equipment.getType(),
                equipment.getContestantClasses().stream().sorted().toList(),
                stats == null ? null : stats.bodyDamage(),
                stats == null ? null : stats.magazineSize(),
                stats == null ? null : stats.reloadSeconds(),
                equipment.getSource(), equipment.getPatchVersion());
    }
}

package hu.mik.pte.prog5.finalstracker.dto;

import hu.mik.pte.prog5.finalstracker.model.Equipment;

public record ComparisonDto(EquipmentDto first, EquipmentDto second) {
    public static ComparisonDto from(Equipment first, Equipment second) {
        return new ComparisonDto(EquipmentDto.from(first), EquipmentDto.from(second));
    }
}

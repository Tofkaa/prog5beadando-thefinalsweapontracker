package hu.mik.pte.prog5.finalstracker.dto;

import hu.mik.pte.prog5.finalstracker.model.SavedComparison;

public record SavedComparisonDto(long id, String name, ComparisonDto comparison) {
    public static SavedComparisonDto from(SavedComparison saved) {
        return new SavedComparisonDto(saved.getId(), saved.getName(),
                ComparisonDto.from(saved.getFirst(), saved.getSecond()));
    }
}

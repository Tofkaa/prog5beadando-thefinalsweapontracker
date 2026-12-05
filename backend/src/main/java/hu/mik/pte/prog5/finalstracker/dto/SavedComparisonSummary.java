package hu.mik.pte.prog5.finalstracker.dto;

import hu.mik.pte.prog5.finalstracker.model.SavedComparison;

public record SavedComparisonSummary(long id, String name, String firstName, String secondName) {
    public static SavedComparisonSummary from(SavedComparison saved) {
        return new SavedComparisonSummary(saved.getId(), saved.getName(),
                saved.getFirst().getName(), saved.getSecond().getName());
    }
}

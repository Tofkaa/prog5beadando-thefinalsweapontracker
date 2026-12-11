package hu.mik.pte.prog5.finalstracker.dto;

import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.PatchChange.Direction;
import hu.mik.pte.prog5.finalstracker.model.PatchChange.StatChange;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PatchNoteDto(String version, LocalDate date, String url, String summary, long revision,
                           List<Change> changes) {
    public record Change(Long id, Long equipmentId, EquipmentType type, String item, Direction direction,
                         String summary, List<StatChange> stats) {}

    public record Edit(String version, LocalDate date, String url, String summary, Long revision,
                       List<ChangeEdit> changes) {}

    public record ChangeEdit(Long id, Long equipmentId, Direction direction, String summary, List<StatEdit> stats) {}

    public record StatEdit(String field, BigDecimal expected, BigDecimal value) {}
}

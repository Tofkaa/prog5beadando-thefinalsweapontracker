package hu.mik.pte.prog5.finalstracker.config;

import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.PatchChange;
import hu.mik.pte.prog5.finalstracker.model.PatchNote;
import hu.mik.pte.prog5.finalstracker.repository.EquipmentRepository;
import hu.mik.pte.prog5.finalstracker.repository.PatchNoteRepository;
import jakarta.persistence.EntityManager;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class PatchNoteSeed implements ApplicationRunner {
    private final JsonMapper json;
    private final PatchNoteRepository patches;
    private final EquipmentRepository equipment;
    private final EntityManager entityManager;

    public PatchNoteSeed(JsonMapper json, PatchNoteRepository patches, EquipmentRepository equipment,
                         EntityManager entityManager) {
        this.json = json;
        this.patches = patches;
        this.equipment = equipment;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(rollbackFor = IOException.class)
    public void run(@NonNull ApplicationArguments args) throws IOException {
        try (var source = new ClassPathResource("patch-notes-seed.json").getInputStream()) {
            var items = equipment.findAllByOrderByTypeAscNameAsc();
            for (var entry : json.readValue(source, SeedPatch[].class)) {
                if (patches.existsById(entry.version())) {
                    continue;
                }
                var patch = new PatchNote(entry.version(), entry.date(), entry.url(), entry.summary());
                patch.replaceChanges(entry.changes().stream().map(change -> {
                    var row = new PatchChange(change.type(), change.item(), change.direction(), change.summary());
                    items.stream().filter(item -> item.getType() == change.type()
                                    && item.getName().equalsIgnoreCase(change.item()))
                            .findFirst().ifPresent(row::link);
                    return row;
                }).toList());
                entityManager.persist(patch);
            }
        }
    }

    private record SeedPatch(String version, LocalDate date, String url, String summary, List<SeedChange> changes) {}
    private record SeedChange(EquipmentType type, String item, PatchChange.Direction direction, String summary) {}
}

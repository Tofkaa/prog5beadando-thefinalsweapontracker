package hu.mik.pte.prog5.finalstracker.config;

import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.GadgetStats;
import hu.mik.pte.prog5.finalstracker.model.WeaponStats;
import hu.mik.pte.prog5.finalstracker.repository.EquipmentRepository;
import jakarta.persistence.EntityManager;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Set;

@Component
@Order(0)
public class EquipmentSeed implements ApplicationRunner {
    private final EquipmentRepository equipmentRepository;
    private final EntityManager entityManager;
    private final JsonMapper json;

    public EquipmentSeed(EquipmentRepository equipmentRepository, EntityManager entityManager, JsonMapper json) {
        this.equipmentRepository = equipmentRepository;
        this.entityManager = entityManager;
        this.json = json;
    }

    @Override
    @Transactional(rollbackFor = IOException.class)
    public void run(@NonNull ApplicationArguments args) throws IOException {
        enableSpecializationsOnExistingSchema();
        if (equipmentRepository.count() != 0) {
            return;
        }

        try (var source = new ClassPathResource("equipment-seed.json").getInputStream()) {
            for (var entry : json.readValue(source, SeedItem[].class)) {
                Equipment item = switch (entry.type()) {
                    case WEAPON -> Equipment.weapon(entry.name(), entry.category(), entry.contestantClasses(),
                            entry.weaponStats(), entry.source(), entry.patchVersion());
                    case GADGET -> Equipment.gadget(entry.name(), entry.category(), entry.contestantClasses(),
                            entry.gadgetStats(), entry.source(), entry.patchVersion());
                    case SPECIALIZATION -> Equipment.specialization(entry.name(), entry.category(),
                            entry.contestantClasses(), entry.gadgetStats(), entry.source(), entry.patchVersion());
                };
                item.assignSeedKey(entry.seedKey());
                item.linkArenyze(entry.arenyzeKey());
                equipmentRepository.save(item);
            }
        }
    }

    private void enableSpecializationsOnExistingSchema() {
        // Existing PostgreSQL volumes retain Hibernate's original enum constraint.
        entityManager.createNativeQuery("""
                DO $$
                BEGIN
                    IF EXISTS (
                        SELECT 1 FROM pg_constraint
                        WHERE conrelid = to_regclass('equipment')
                          AND conname = 'equipment_type_check'
                          AND pg_get_constraintdef(oid) NOT LIKE '%SPECIALIZATION%'
                    ) THEN
                        ALTER TABLE equipment DROP CONSTRAINT equipment_type_check;
                        ALTER TABLE equipment ADD CONSTRAINT equipment_type_check
                            CHECK (type IN ('WEAPON', 'GADGET', 'SPECIALIZATION'));
                    END IF;
                END;
                $$
                """).executeUpdate();
    }

    private record SeedItem(EquipmentType type, String name, String category, Set<ContestantClass> contestantClasses,
                            String source, String patchVersion, WeaponStats weaponStats, GadgetStats gadgetStats,
                            String seedKey, String arenyzeKey) {}
}

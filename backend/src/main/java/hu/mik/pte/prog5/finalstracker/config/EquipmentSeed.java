package hu.mik.pte.prog5.finalstracker.config;

import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.GadgetStats;
import hu.mik.pte.prog5.finalstracker.model.WeaponStats;
import hu.mik.pte.prog5.finalstracker.repository.EquipmentRepository;
import jakarta.persistence.EntityManager;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Set;

import static hu.mik.pte.prog5.finalstracker.model.ContestantClass.HEAVY;
import static hu.mik.pte.prog5.finalstracker.model.ContestantClass.LIGHT;
import static hu.mik.pte.prog5.finalstracker.model.ContestantClass.MEDIUM;
import static java.math.BigDecimal.valueOf;

@Component
@Order(0)
public class EquipmentSeed implements ApplicationRunner {
    private static final String DEMO_SOURCE = "Demo data";
    private static final Set<String> LEGACY_WEAPONS = Set.of("AKM", "FCAR");
    private static final Set<ContestantClass> ALL_CLASSES = Set.of(LIGHT, MEDIUM, HEAVY);
    private final EquipmentRepository equipmentRepository;
    private final EntityManager entityManager;

    public EquipmentSeed(EquipmentRepository equipmentRepository, EntityManager entityManager) {
        this.equipmentRepository = equipmentRepository;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        enableSpecializationsOnExistingSchema();
        addWeapon("AKM", "Assault rifles", MEDIUM,
                new WeaponStats(valueOf(20), 36, new BigDecimal("2.50"), valueOf(30), 600,
                        valueOf(28), valueOf(38), new BigDecimal("0.58")));
        addWeapon("FCAR", "Assault rifles", MEDIUM,
                new WeaponStats(valueOf(25), 25, new BigDecimal("1.90"), valueOf(38), 560,
                        valueOf(34), valueOf(48), new BigDecimal("0.65")));
        addWeapon("XP-54", "Submachine guns", LIGHT,
                new WeaponStats(valueOf(16), 30, new BigDecimal("2.20"), valueOf(24), 800,
                        valueOf(18), valueOf(30), new BigDecimal("0.48")));
        addWeapon("V9S", "Handguns", LIGHT,
                new WeaponStats(valueOf(36), 16, new BigDecimal("1.40"), valueOf(54), 400,
                        valueOf(16), valueOf(29), new BigDecimal("0.50")));
        addWeapon("Lewis Gun", "Light machine guns", HEAVY,
                new WeaponStats(valueOf(22), 47, new BigDecimal("3.40"), valueOf(33), 540,
                        valueOf(27), valueOf(45), new BigDecimal("0.62")));
        addWeapon("M60", "Light machine guns", HEAVY,
                new WeaponStats(valueOf(21), 70, new BigDecimal("3.60"), valueOf(32), 580,
                        valueOf(25), valueOf(42), new BigDecimal("0.55")));

        addGadget("Frag Grenade", "Grenades", ALL_CLASSES, new GadgetStats(2, BigDecimal.valueOf(20), null));
        addGadget("Pyro Grenade", "Grenades", ALL_CLASSES,
                new GadgetStats(1, BigDecimal.valueOf(24), BigDecimal.valueOf(8)));
        addGadget("Goo Grenade", "Fortification", ALL_CLASSES, new GadgetStats(2, BigDecimal.valueOf(16), null));
        addGadget("Gateway", "Mobility", Set.of(LIGHT),
                new GadgetStats(2, BigDecimal.valueOf(25), BigDecimal.valueOf(20)));
        addGadget("Defibrillator", "Support", Set.of(MEDIUM), new GadgetStats(1, BigDecimal.valueOf(45), null));
        addGadget("Dome Shield", "Fortification", Set.of(HEAVY),
                new GadgetStats(1, BigDecimal.valueOf(26), BigDecimal.valueOf(6)));

        addSpecialization("Evasive Dash", LIGHT, new GadgetStats(null, valueOf(5), null, 2, null, null));
        addSpecialization("Grappling Hook", LIGHT, new GadgetStats(null, valueOf(4), null, 1, null, null));
        addSpecialization("Guardian Turret", MEDIUM, new GadgetStats(null, null, null, null, valueOf(6), valueOf(300)));
        addSpecialization("Mesh Shield", HEAVY, new GadgetStats(null, null, null, null, null, valueOf(850)));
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

    private void addWeapon(String name, String category, ContestantClass contestantClass, WeaponStats stats) {
        Equipment existing = seed(Equipment.weapon(name, category, Set.of(contestantClass), stats, DEMO_SOURCE, null));
        if (existing != null && isUnchangedLegacyWeapon(existing, contestantClass, stats)) {
            existing.updateWeaponDetails(category, stats);
        }
    }

    private boolean isUnchangedLegacyWeapon(Equipment weapon, ContestantClass contestantClass, WeaponStats expected) {
        if (!LEGACY_WEAPONS.contains(weapon.getName()) || weapon.isArchived()
                || !DEMO_SOURCE.equals(weapon.getSource()) || weapon.getPatchVersion() != null
                || weapon.getCategory() != null || !weapon.getContestantClasses().equals(Set.of(contestantClass))) {
            return false;
        }
        WeaponStats current = weapon.getWeaponStats();
        return current != null
                && current.bodyDamage() != null && current.bodyDamage().compareTo(expected.bodyDamage()) == 0
                && Objects.equals(current.magazineSize(), expected.magazineSize())
                && current.reloadSeconds() != null && current.reloadSeconds().compareTo(expected.reloadSeconds()) == 0
                && current.headshotDamage() == null && current.fireRateRpm() == null
                && current.falloffStartMeters() == null && current.falloffEndMeters() == null
                && current.minimumDamageMultiplier() == null;
    }

    private void addGadget(String name, String category, Set<ContestantClass> contestantClasses, GadgetStats stats) {
        seed(Equipment.gadget(name, category, contestantClasses, stats, DEMO_SOURCE, null));
    }

    private void addSpecialization(String name, ContestantClass contestantClass, GadgetStats stats) {
        seed(Equipment.specialization(name, "Specializations", Set.of(contestantClass), stats, DEMO_SOURCE, null));
    }

    private Equipment seed(Equipment proposed) {
        String key = proposed.getType().name() + ":" + proposed.getName();
        if (equipmentRepository.existsBySeedKey(key)) {
            return null;
        }

        Equipment existing = equipmentRepository.findByTypeAndName(proposed.getType(), proposed.getName())
                .orElse(proposed);
        existing.assignSeedKey(key);
        return equipmentRepository.save(existing);
    }
}

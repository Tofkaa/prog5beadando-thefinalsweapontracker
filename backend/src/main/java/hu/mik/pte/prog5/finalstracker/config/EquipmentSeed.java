package hu.mik.pte.prog5.finalstracker.config;

import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.GadgetStats;
import hu.mik.pte.prog5.finalstracker.model.WeaponStats;
import hu.mik.pte.prog5.finalstracker.repository.EquipmentRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Set;

import static hu.mik.pte.prog5.finalstracker.model.ContestantClass.HEAVY;
import static hu.mik.pte.prog5.finalstracker.model.ContestantClass.LIGHT;
import static hu.mik.pte.prog5.finalstracker.model.ContestantClass.MEDIUM;

@Component
public class EquipmentSeed implements ApplicationRunner {
    private static final String DEMO_SOURCE = "Demo data";
    private static final Set<String> LEGACY_WEAPONS = Set.of("AKM", "FCAR");
    private static final Set<ContestantClass> ALL_CLASSES = Set.of(LIGHT, MEDIUM, HEAVY);
    private final EquipmentRepository equipmentRepository;

    public EquipmentSeed(EquipmentRepository equipmentRepository) {
        this.equipmentRepository = equipmentRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        addWeapon("AKM", "Assault rifles", MEDIUM,
                new WeaponStats(20, 36, new BigDecimal("2.50"), 30, 600, 28, 38, new BigDecimal("0.58")));
        addWeapon("FCAR", "Assault rifles", MEDIUM,
                new WeaponStats(25, 25, new BigDecimal("1.90"), 38, 560, 34, 48, new BigDecimal("0.65")));
        addWeapon("XP-54", "Submachine guns", LIGHT,
                new WeaponStats(16, 30, new BigDecimal("2.20"), 24, 800, 18, 30, new BigDecimal("0.48")));
        addWeapon("V9S", "Handguns", LIGHT,
                new WeaponStats(36, 16, new BigDecimal("1.40"), 54, 400, 16, 29, new BigDecimal("0.50")));
        addWeapon("Lewis Gun", "Light machine guns", HEAVY,
                new WeaponStats(22, 47, new BigDecimal("3.40"), 33, 540, 27, 45, new BigDecimal("0.62")));
        addWeapon("M60", "Light machine guns", HEAVY,
                new WeaponStats(21, 70, new BigDecimal("3.60"), 32, 580, 25, 42, new BigDecimal("0.55")));

        addGadget("Frag Grenade", "Grenades", ALL_CLASSES, new GadgetStats(2, BigDecimal.valueOf(20), null));
        addGadget("Pyro Grenade", "Grenades", ALL_CLASSES,
                new GadgetStats(1, BigDecimal.valueOf(24), BigDecimal.valueOf(8)));
        addGadget("Goo Grenade", "Fortification", ALL_CLASSES, new GadgetStats(2, BigDecimal.valueOf(16), null));
        addGadget("Gateway", "Mobility", Set.of(LIGHT),
                new GadgetStats(2, BigDecimal.valueOf(25), BigDecimal.valueOf(20)));
        addGadget("Defibrillator", "Support", Set.of(MEDIUM), new GadgetStats(1, BigDecimal.valueOf(45), null));
        addGadget("Dome Shield", "Fortification", Set.of(HEAVY),
                new GadgetStats(1, BigDecimal.valueOf(26), BigDecimal.valueOf(6)));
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
                && Objects.equals(current.bodyDamage(), expected.bodyDamage())
                && Objects.equals(current.magazineSize(), expected.magazineSize())
                && current.reloadSeconds() != null && current.reloadSeconds().compareTo(expected.reloadSeconds()) == 0
                && current.headshotDamage() == null && current.fireRateRpm() == null
                && current.falloffStartMeters() == null && current.falloffEndMeters() == null
                && current.minimumDamageMultiplier() == null;
    }

    private void addGadget(String name, String category, Set<ContestantClass> contestantClasses, GadgetStats stats) {
        seed(Equipment.gadget(name, category, contestantClasses, stats, DEMO_SOURCE, null));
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

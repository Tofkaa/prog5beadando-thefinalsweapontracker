package hu.mik.pte.prog5.finalstracker.config;

import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.WeaponStats;
import hu.mik.pte.prog5.finalstracker.repository.EquipmentRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

@Component
public class EquipmentSeed implements ApplicationRunner {
    private final EquipmentRepository equipmentRepository;

    public EquipmentSeed(EquipmentRepository equipmentRepository) {
        this.equipmentRepository = equipmentRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        addWeapon("AKM", new WeaponStats(20, 36, new BigDecimal("2.50"), null, null, null, null, null));
        addWeapon("FCAR", new WeaponStats(25, 25, new BigDecimal("1.90"), null, null, null, null, null));
    }

    private void addWeapon(String name, WeaponStats stats) {
        if (!equipmentRepository.existsByTypeAndName(EquipmentType.WEAPON, name)) {
            Equipment weapon = Equipment.weapon(name, null, Set.of(ContestantClass.MEDIUM),
                    stats, "Demo data", null);
            equipmentRepository.save(weapon);
        }
    }
}

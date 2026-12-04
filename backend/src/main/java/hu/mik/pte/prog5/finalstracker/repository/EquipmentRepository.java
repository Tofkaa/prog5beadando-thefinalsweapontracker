package hu.mik.pte.prog5.finalstracker.repository;

import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    boolean existsByTypeAndName(EquipmentType type, String name);
    List<Equipment> findByTypeAndArchivedFalseOrderByName(EquipmentType type);
    Optional<Equipment> findByIdAndArchivedFalse(long id);
}

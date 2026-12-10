package hu.mik.pte.prog5.finalstracker.repository;

import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    Optional<Equipment> findByTypeAndName(EquipmentType type, String name);
    boolean existsBySeedKey(String seedKey);
    List<Equipment> findAllByOrderByTypeAscNameAsc();

    @Query("""
            select equipment from Equipment equipment
            where equipment.type = :type and equipment.archived = false
                and locate(lower(:query), lower(equipment.name)) > 0
                and (:contestantClass is null or :contestantClass member of equipment.contestantClasses)
            order by equipment.name
            """)
    List<Equipment> findActiveEquipment(EquipmentType type, String query, ContestantClass contestantClass);

    Optional<Equipment> findByIdAndArchivedFalse(long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select item from Equipment item where item.id = :id")
    Optional<Equipment> findByIdForUpdate(long id);
}

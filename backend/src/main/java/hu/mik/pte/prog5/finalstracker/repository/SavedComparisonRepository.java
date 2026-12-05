package hu.mik.pte.prog5.finalstracker.repository;

import hu.mik.pte.prog5.finalstracker.model.SavedComparison;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavedComparisonRepository extends JpaRepository<SavedComparison, Long> {
    @EntityGraph(attributePaths = {"first", "second"})
    List<SavedComparison> findByOwnerUsernameOrderByIdDesc(String username);

    Optional<SavedComparison> findByIdAndOwnerUsername(long id, String username);
}

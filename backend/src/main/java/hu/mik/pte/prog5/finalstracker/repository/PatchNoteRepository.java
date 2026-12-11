package hu.mik.pte.prog5.finalstracker.repository;

import hu.mik.pte.prog5.finalstracker.model.PatchNote;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PatchNoteRepository extends JpaRepository<PatchNote, String> {
    List<PatchNote> findAllByOrderByReleaseDateDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select patch from PatchNote patch where patch.version = :version")
    Optional<PatchNote> findForUpdate(String version);
}

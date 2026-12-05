package hu.mik.pte.prog5.finalstracker.repository;

import hu.mik.pte.prog5.finalstracker.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUsername(String username);
    boolean existsByUsername(String username);
}

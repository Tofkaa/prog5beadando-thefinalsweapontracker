package hu.mik.pte.prog5.finalstracker.service;

import hu.mik.pte.prog5.finalstracker.dto.SavedComparisonDto;
import hu.mik.pte.prog5.finalstracker.dto.SavedComparisonSummary;
import hu.mik.pte.prog5.finalstracker.model.Account;
import hu.mik.pte.prog5.finalstracker.model.SavedComparison;
import hu.mik.pte.prog5.finalstracker.repository.AccountRepository;
import hu.mik.pte.prog5.finalstracker.repository.SavedComparisonRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SavedComparisonService {
    private final SavedComparisonRepository savedComparisons;
    private final AccountRepository accounts;
    private final EquipmentService equipment;

    public SavedComparisonService(SavedComparisonRepository savedComparisons, AccountRepository accounts,
                                  EquipmentService equipment) {
        this.savedComparisons = savedComparisons;
        this.accounts = accounts;
        this.equipment = equipment;
    }

    public List<SavedComparisonSummary> list(String username) {
        return savedComparisons.findByOwnerUsernameOrderByIdDesc(username).stream()
                .map(SavedComparisonSummary::from)
                .toList();
    }

    public SavedComparisonDto get(String username, long id) {
        return SavedComparisonDto.from(findOwned(username, id));
    }

    @Transactional
    public SavedComparisonSummary save(String username, String name, Long firstId, Long secondId) {
        String validatedName = validateName(name);
        if (firstId == null || secondId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select two equipment items.");
        }
        EquipmentService.EquipmentPair pair = equipment.resolveActivePair(firstId, secondId);
        Account owner = accounts.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        SavedComparison saved = savedComparisons.save(
                new SavedComparison(validatedName, owner, pair.first(), pair.second()));
        return SavedComparisonSummary.from(saved);
    }

    @Transactional
    public void rename(String username, long id, String name) {
        findOwned(username, id).rename(validateName(name));
    }

    @Transactional
    public void delete(String username, long id) {
        savedComparisons.delete(findOwned(username, id));
    }

    private SavedComparison findOwned(String username, long id) {
        return savedComparisons.findByIdAndOwnerUsername(id, username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saved comparison not found."));
    }

    private String validateName(String name) {
        String normalized = name == null ? "" : name.strip();
        if (normalized.isEmpty() || normalized.length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Enter a comparison name of 1–80 characters.");
        }
        return normalized;
    }
}

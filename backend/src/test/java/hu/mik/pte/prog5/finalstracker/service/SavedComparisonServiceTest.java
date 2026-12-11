package hu.mik.pte.prog5.finalstracker.service;

import hu.mik.pte.prog5.finalstracker.model.Account;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.SavedComparison;
import hu.mik.pte.prog5.finalstracker.repository.AccountRepository;
import hu.mik.pte.prog5.finalstracker.repository.EquipmentRepository;
import hu.mik.pte.prog5.finalstracker.repository.SavedComparisonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SavedComparisonServiceTest {
    @Mock
    private SavedComparisonRepository savedComparisons;
    @Mock
    private AccountRepository accounts;
    @Mock
    private EquipmentRepository equipment;

    private SavedComparisonService service;

    @BeforeEach
    void setUp() {
        service = new SavedComparisonService(savedComparisons, accounts, new EquipmentService(equipment));
    }

    @Test
    void refusesToReadRenameOrDeleteAnotherUsersComparison() {
        when(savedComparisons.findByIdAndOwnerUsername(7L, "other_user")).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.get("other_user", 7L)).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.rename("other_user", 7L, "New name")).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.delete("other_user", 7L)).getStatusCode());
        verify(savedComparisons, never()).delete(any());
    }

    @Test
    void trimsTheNameWhenTheOwnerRenamesAComparison() {
        var first = Equipment.weapon("AKM", null, Set.of(), null, "Test", null);
        var second = Equipment.weapon("FCAR", null, Set.of(), null, "Test", null);
        var saved = new SavedComparison("Original", new Account("owner", "hash"), first, second);
        when(savedComparisons.findByIdAndOwnerUsername(7L, "owner")).thenReturn(Optional.of(saved));

        service.rename("owner", 7L, "  New name  ");

        assertEquals("New name", saved.getName());
    }

    @Test
    void rejectsBlankNameBeforeAnyLookups() {
        var error = assertThrows(ResponseStatusException.class, () -> service.save("owner", "  ", 1L, 2L));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(savedComparisons, accounts, equipment);
    }
}

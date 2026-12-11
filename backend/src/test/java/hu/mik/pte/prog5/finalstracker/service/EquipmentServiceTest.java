package hu.mik.pte.prog5.finalstracker.service;

import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.repository.EquipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {
    @Mock
    private EquipmentRepository repository;

    private EquipmentService service;

    @BeforeEach
    void setUp() {
        service = new EquipmentService(repository);
    }

    @Test
    void comparesSameTypeInSelectionOrder() {
        when(repository.findByIdAndArchivedFalse(8L)).thenReturn(Optional.of(weapon("FCAR")));
        when(repository.findByIdAndArchivedFalse(3L)).thenReturn(Optional.of(weapon("AKM")));

        var comparison = service.compare(8L, 3L);

        assertEquals("FCAR", comparison.first().name());
        assertEquals("AKM", comparison.second().name());
    }

    @ParameterizedTest
    @CsvSource({"3, 3", "0, 3", "3, -1"})
    void rejectsInvalidSelectionsBeforeReadingTheCatalog(long firstId, long secondId) {
        var error = assertThrows(ResponseStatusException.class, () -> service.compare(firstId, secondId));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsComparisonAcrossEquipmentTypes() {
        var gadget = Equipment.gadget("Dome Shield", "Defensive", Set.of(ContestantClass.HEAVY),
                null, "Test", "12.3.0");
        when(repository.findByIdAndArchivedFalse(3L)).thenReturn(Optional.of(weapon("AKM")));
        when(repository.findByIdAndArchivedFalse(4L)).thenReturn(Optional.of(gadget));

        var error = assertThrows(ResponseStatusException.class, () -> service.compare(3L, 4L));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void reportsMissingActiveEquipment() {
        when(repository.findByIdAndArchivedFalse(3L)).thenReturn(Optional.of(weapon("AKM")));
        when(repository.findByIdAndArchivedFalse(4L)).thenReturn(Optional.empty());

        var error = assertThrows(ResponseStatusException.class, () -> service.compare(3L, 4L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    private Equipment weapon(String name) {
        return Equipment.weapon(name, "Assault Rifle", Set.of(ContestantClass.MEDIUM), null, "Test", "12.3.0");
    }
}

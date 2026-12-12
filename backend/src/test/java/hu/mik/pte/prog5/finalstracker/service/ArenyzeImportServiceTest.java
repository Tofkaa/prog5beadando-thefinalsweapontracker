package hu.mik.pte.prog5.finalstracker.service;

import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.repository.EquipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArenyzeImportServiceTest {
    @Mock
    private ArenyzeClient client;
    @Mock
    private EquipmentRepository repository;

    private ArenyzeImportService service;

    @BeforeEach
    void setUp() {
        service = new ArenyzeImportService(client, repository, new CatalogAdminService(repository));
        when(client.items(EquipmentType.GADGET)).thenReturn(List.of());
        when(client.items(EquipmentType.SPECIALIZATION)).thenReturn(List.of());
    }

    @Test
    void importsTheFirstMatchingWeaponAndSkipsDuplicateAndInexactStats() {
        when(client.items(EquipmentType.WEAPON)).thenReturn(List.of(
                weapon("akm", "AKM", "21"),
                weapon("akm", "Duplicate", "22"),
                weapon("fcar", "FCAR", "24.005")));

        var preview = service.preview();
        assertEquals(1, preview.changes().size());
        assertEquals(List.of("Duplicate: duplicate Arenyze item",
                "FCAR: a stat cannot be represented without rounding"), preview.skipped());

        service.apply(preview);

        var saved = ArgumentCaptor.forClass(Equipment.class);
        verify(repository).save(saved.capture());
        assertEquals("WEAPON:akm", saved.getValue().getArenyzeKey());
        assertEquals(Set.of(ContestantClass.MEDIUM), saved.getValue().getContestantClasses());
        assertEquals(new BigDecimal("21.00"), saved.getValue().getWeaponStats().bodyDamage());
    }

    @Test
    void protectsReviewedAndArchivedRowsFromImport() {
        var reviewed = Equipment.weapon("AKM", "Assault Rifle", Set.of(ContestantClass.MEDIUM),
                null, "Embark", "12.7.0");
        reviewed.linkArenyze("WEAPON:akm");
        var archived = Equipment.weapon("FCAR", "Assault Rifle", Set.of(ContestantClass.MEDIUM),
                null, "Arenyze", null);
        archived.linkArenyze("WEAPON:fcar");
        archived.archive();
        when(repository.findAllByOrderByTypeAscNameAsc()).thenReturn(List.of(reviewed, archived));
        when(client.items(EquipmentType.WEAPON)).thenReturn(List.of(
                weapon("akm", "AKM", "21"), weapon("fcar", "FCAR", "25")));

        var preview = service.preview();

        assertTrue(preview.changes().isEmpty());
        assertEquals(List.of("AKM: has locally reviewed stats", "FCAR: matched a local or archived item"),
                preview.skipped());
    }

    private ArenyzeClient.Item weapon(String slug, String name, String damage) {
        var stats = new ArenyzeClient.Stats(new BigDecimal(damage), null, null, null, null, null, null, null,
                null, null, null, null, null, null);
        return new ArenyzeClient.Item("weapon", slug, name, null, "Medium", List.of(), stats);
    }
}

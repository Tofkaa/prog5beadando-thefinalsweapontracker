package hu.mik.pte.prog5.finalstracker.service;

import hu.mik.pte.prog5.finalstracker.dto.ComparisonDto;
import hu.mik.pte.prog5.finalstracker.dto.EquipmentDto;
import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.Equipment;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.repository.EquipmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EquipmentService {
    private final EquipmentRepository equipmentRepository;

    public EquipmentService(EquipmentRepository equipmentRepository) {
        this.equipmentRepository = equipmentRepository;
    }

    public List<EquipmentDto> listEquipment(EquipmentType type, String query, ContestantClass contestantClass) {
        return equipmentRepository.findActiveEquipment(type, query.strip(), contestantClass).stream()
                .map(EquipmentDto::from)
                .toList();
    }

    public ComparisonDto compare(long firstId, long secondId) {
        EquipmentPair pair = resolveActivePair(firstId, secondId);
        return ComparisonDto.from(pair.first(), pair.second());
    }

    EquipmentPair resolveActivePair(long firstId, long secondId) {
        if (firstId <= 0 || secondId <= 0 || firstId == secondId) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select two different equipment items.");
        }
        Equipment first = findActiveEquipment(firstId);
        Equipment second = findActiveEquipment(secondId);
        if (first.getType() != second.getType()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Equipment types must match.");
        }
        return new EquipmentPair(first, second);
    }

    private Equipment findActiveEquipment(long id) {
        return equipmentRepository.findByIdAndArchivedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment item not found."));
    }

    record EquipmentPair(Equipment first, Equipment second) {}
}

package hu.mik.pte.prog5.finalstracker.controller;

import hu.mik.pte.prog5.finalstracker.dto.ComparisonDto;
import hu.mik.pte.prog5.finalstracker.dto.EquipmentDto;
import hu.mik.pte.prog5.finalstracker.service.EquipmentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EquipmentController {
    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping("/weapons")
    public List<EquipmentDto> listWeapons() {
        return equipmentService.listWeapons();
    }

    @GetMapping("/comparisons")
    public ComparisonDto compare(@RequestParam long firstId, @RequestParam long secondId) {
        return equipmentService.compare(firstId, secondId);
    }
}

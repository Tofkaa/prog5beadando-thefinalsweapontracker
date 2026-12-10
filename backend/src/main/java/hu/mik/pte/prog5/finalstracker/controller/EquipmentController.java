package hu.mik.pte.prog5.finalstracker.controller;

import hu.mik.pte.prog5.finalstracker.dto.ComparisonDto;
import hu.mik.pte.prog5.finalstracker.dto.EquipmentDto;
import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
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
    public List<EquipmentDto> listWeapons(@RequestParam(defaultValue = "") String q,
                                          @RequestParam(required = false) ContestantClass contestantClass) {
        return equipmentService.listEquipment(EquipmentType.WEAPON, q, contestantClass);
    }

    @GetMapping("/gadgets")
    public List<EquipmentDto> listGadgets(@RequestParam(defaultValue = "") String q,
                                         @RequestParam(required = false) ContestantClass contestantClass) {
        return equipmentService.listEquipment(EquipmentType.GADGET, q, contestantClass);
    }

    @GetMapping("/specializations")
    public List<EquipmentDto> listSpecializations(@RequestParam(defaultValue = "") String q,
                                                  @RequestParam(required = false) ContestantClass contestantClass) {
        return equipmentService.listEquipment(EquipmentType.SPECIALIZATION, q, contestantClass);
    }

    @GetMapping("/comparisons")
    public ComparisonDto compare(@RequestParam long firstId, @RequestParam long secondId) {
        return equipmentService.compare(firstId, secondId);
    }
}

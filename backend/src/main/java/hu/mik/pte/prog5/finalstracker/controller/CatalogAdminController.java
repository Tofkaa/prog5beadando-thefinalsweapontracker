package hu.mik.pte.prog5.finalstracker.controller;

import hu.mik.pte.prog5.finalstracker.dto.EquipmentDto;
import hu.mik.pte.prog5.finalstracker.dto.EquipmentRequest;
import hu.mik.pte.prog5.finalstracker.service.CatalogAdminService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/equipment")
public class CatalogAdminController {
    private final CatalogAdminService catalog;

    public CatalogAdminController(CatalogAdminService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<EquipmentDto> list() {
        return catalog.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipmentDto create(@RequestBody EquipmentRequest request) {
        return catalog.create(request);
    }

    @PutMapping("/{id}")
    public EquipmentDto update(@PathVariable long id, @RequestBody EquipmentRequest request) {
        return catalog.update(id, request);
    }

    @PatchMapping("/{id}/archive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable long id) {
        catalog.archive(id);
    }
}

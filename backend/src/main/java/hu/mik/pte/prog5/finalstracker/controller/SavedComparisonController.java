package hu.mik.pte.prog5.finalstracker.controller;

import hu.mik.pte.prog5.finalstracker.dto.SavedComparisonDto;
import hu.mik.pte.prog5.finalstracker.dto.SavedComparisonSummary;
import hu.mik.pte.prog5.finalstracker.service.SavedComparisonService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/saved-comparisons")
public class SavedComparisonController {
    private final SavedComparisonService service;

    public SavedComparisonController(SavedComparisonService service) {
        this.service = service;
    }

    @GetMapping
    public List<SavedComparisonSummary> list(Principal owner) {
        return service.list(owner.getName());
    }

    @GetMapping("/{id}")
    public SavedComparisonDto get(Principal owner, @PathVariable long id) {
        return service.get(owner.getName(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SavedComparisonSummary save(Principal owner, @RequestBody SaveRequest request) {
        return service.save(owner.getName(), request.name(), request.firstId(), request.secondId());
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void rename(Principal owner, @PathVariable long id, @RequestBody RenameRequest request) {
        service.rename(owner.getName(), id, request.name());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal owner, @PathVariable long id) {
        service.delete(owner.getName(), id);
    }

    public record SaveRequest(String name, Long firstId, Long secondId) {}
    public record RenameRequest(String name) {}
}

package hu.mik.pte.prog5.finalstracker.controller;

import hu.mik.pte.prog5.finalstracker.service.ArenyzeImportService;
import hu.mik.pte.prog5.finalstracker.service.ArenyzeImportService.Preview;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/arenyze")
public class ArenyzeImportController {
    private static final String PENDING_PREVIEW = ArenyzeImportController.class.getName() + ".preview";
    private final ArenyzeImportService imports;

    public ArenyzeImportController(ArenyzeImportService imports) {
        this.imports = imports;
    }

    @PostMapping("/preview")
    public Preview preview(HttpSession session) {
        session.removeAttribute(PENDING_PREVIEW);
        Preview preview = imports.preview();
        session.setAttribute(PENDING_PREVIEW, preview);
        return preview;
    }

    @PostMapping("/preview/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apply(@PathVariable UUID id, HttpSession session) {
        if (!(session.getAttribute(PENDING_PREVIEW) instanceof Preview preview) || !preview.id().equals(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Load a new Arenyze preview before importing.");
        }
        imports.apply(preview);
        session.removeAttribute(PENDING_PREVIEW);
    }
}

package hu.mik.pte.prog5.finalstracker.controller;

import hu.mik.pte.prog5.finalstracker.dto.PatchNoteDto;
import hu.mik.pte.prog5.finalstracker.service.PatchNoteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PatchNoteController {
    private final PatchNoteService patches;

    public PatchNoteController(PatchNoteService patches) {
        this.patches = patches;
    }

    @GetMapping("/api/patch-notes")
    public List<PatchNoteDto> list() {
        return patches.list();
    }

    @PostMapping("/api/admin/patch-notes")
    @ResponseStatus(HttpStatus.CREATED)
    public PatchNoteDto create(@RequestBody PatchNoteDto.Edit edit) {
        return patches.create(edit);
    }

    @PutMapping("/api/admin/patch-notes/{version}")
    public PatchNoteDto update(@PathVariable String version, @RequestBody PatchNoteDto.Edit edit) {
        return patches.update(version, edit);
    }
}

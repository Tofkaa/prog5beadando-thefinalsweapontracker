package hu.mik.pte.prog5.finalstracker.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class PatchNote {
    @Id
    @Column(length = 24)
    private String version;

    @Column(nullable = false)
    private LocalDate releaseDate;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(nullable = false, length = 4000)
    private String summary;

    private long revision;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "patch_version")
    @OrderColumn(name = "display_order")
    private List<PatchChange> changes = new ArrayList<>();

    protected PatchNote() {}

    public PatchNote(String version, LocalDate releaseDate, String url, String summary) {
        this.version = version;
        edit(releaseDate, url, summary);
    }

    public void edit(LocalDate releaseDate, String url, String summary) {
        this.releaseDate = releaseDate;
        this.url = url;
        this.summary = summary;
        revision++;
    }

    public void replaceChanges(List<PatchChange> entries) {
        changes.clear();
        changes.addAll(entries);
    }

    public String getVersion() { return version; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public String getUrl() { return url; }
    public String getSummary() { return summary; }
    public long getRevision() { return revision; }
    public List<PatchChange> getChanges() { return List.copyOf(changes); }
}

package hu.mik.pte.prog5.finalstracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "saved_comparisons")
public class SavedComparison {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    private Account owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "first_equipment_id", nullable = false, updatable = false)
    private Equipment first;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "second_equipment_id", nullable = false, updatable = false)
    private Equipment second;

    protected SavedComparison() {}

    public SavedComparison(String name, Account owner, Equipment first, Equipment second) {
        this.name = name;
        this.owner = owner;
        this.first = first;
        this.second = second;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Equipment getFirst() { return first; }
    public Equipment getSecond() { return second; }

    public void rename(String name) {
        this.name = name;
    }
}

package hu.mik.pte.prog5.finalstracker.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
public class PatchChange {
    public enum Direction { BUFF, NERF }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Equipment equipment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EquipmentType itemType;

    @Column(nullable = false)
    private String itemName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Direction direction;

    @Column(nullable = false, length = 2000)
    private String summary;

    @ElementCollection
    @CollectionTable(name = "patch_stat_change", joinColumns = @JoinColumn(name = "patch_change_id"))
    @OrderColumn(name = "display_order")
    private List<StatChange> stats = new ArrayList<>();

    protected PatchChange() {}

    public PatchChange(EquipmentType itemType, String itemName, Direction direction, String summary) {
        this.itemType = itemType;
        this.itemName = itemName;
        describe(direction, summary);
    }

    public void link(Equipment equipment) {
        this.equipment = equipment;
        this.itemType = equipment.getType();
        this.itemName = equipment.getName();
    }

    public void describe(Direction direction, String summary) {
        this.direction = direction;
        this.summary = summary;
    }

    public void replaceStats(List<StatChange> entries) {
        stats.clear();
        stats.addAll(entries);
    }

    public Long getId() { return id; }
    public Equipment getEquipment() { return equipment; }
    public EquipmentType getItemType() { return itemType; }
    public String getItemName() { return itemName; }
    public Direction getDirection() { return direction; }
    public String getSummary() { return summary; }
    public List<StatChange> getStats() { return List.copyOf(stats); }

    @Embeddable
    public record StatChange(@Column(name = "stat_field", nullable = false) String field,
                             @Column(name = "before_value", precision = 12, scale = 2) BigDecimal before,
                             @Column(name = "after_value", precision = 12, scale = 2) BigDecimal after) {}
}

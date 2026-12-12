package hu.mik.pte.prog5.finalstracker.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"type", "name"}))
public class Equipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String category;

    @Column(unique = true)
    private String seedKey;

    @Column(unique = true)
    private String arenyzeKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EquipmentType type;

    @ElementCollection
    @CollectionTable(name = "equipment_class", joinColumns = @JoinColumn(name = "equipment_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "contestant_class", nullable = false)
    private Set<ContestantClass> contestantClasses = new HashSet<>();

    @Embedded
    private WeaponStats weaponStats;

    @Embedded
    private GadgetStats gadgetStats;

    @Column(nullable = false)
    private String source;

    private String patchVersion;

    @Column(nullable = false)
    private boolean archived;

    protected Equipment() {}

    private Equipment(String name, String category, EquipmentType type, Set<ContestantClass> contestantClasses,
                      WeaponStats weaponStats, GadgetStats gadgetStats, String source, String patchVersion) {
        this.name = name;
        this.category = category;
        this.type = type;
        this.contestantClasses.addAll(contestantClasses);
        this.weaponStats = weaponStats;
        this.gadgetStats = gadgetStats;
        this.source = source;
        this.patchVersion = patchVersion;
    }

    public static Equipment create(EquipmentType type, String name, String category, Set<ContestantClass> classes,
                                   WeaponStats weaponStats, GadgetStats gadgetStats, String source, String patchVersion) {
        return switch (type) {
            case WEAPON -> weapon(name, category, classes, weaponStats, source, patchVersion);
            case GADGET -> gadget(name, category, classes, gadgetStats, source, patchVersion);
            case SPECIALIZATION -> specialization(name, category, classes, gadgetStats, source, patchVersion);
        };
    }

    public static Equipment weapon(String name, String category, Set<ContestantClass> contestantClasses,
                                   WeaponStats stats, String source, String patchVersion) {
        return new Equipment(name, category, EquipmentType.WEAPON, contestantClasses, stats, null, source, patchVersion);
    }

    public static Equipment gadget(String name, String category, Set<ContestantClass> contestantClasses,
                                   GadgetStats stats, String source, String patchVersion) {
        return new Equipment(name, category, EquipmentType.GADGET, contestantClasses, null, stats, source, patchVersion);
    }

    public static Equipment specialization(String name, String category, Set<ContestantClass> contestantClasses,
                                            GadgetStats stats, String source, String patchVersion) {
        return new Equipment(name, category, EquipmentType.SPECIALIZATION, contestantClasses, null, stats, source,
                patchVersion);
    }

    public void updateVerifiedStats(WeaponStats weaponStats, GadgetStats gadgetStats, String source, String patchVersion) {
        this.weaponStats = weaponStats;
        this.gadgetStats = gadgetStats;
        this.source = source;
        this.patchVersion = patchVersion;
    }

    public void assignSeedKey(String seedKey) {
        this.seedKey = seedKey;
    }

    public void linkArenyze(String key) {
        arenyzeKey = key;
    }

    public void edit(String name, String category, Set<ContestantClass> classes, WeaponStats weaponStats,
                     GadgetStats gadgetStats, String source, String patchVersion) {
        this.name = name;
        this.category = category;
        contestantClasses.clear();
        contestantClasses.addAll(classes);
        this.weaponStats = weaponStats;
        this.gadgetStats = gadgetStats;
        this.source = source;
        this.patchVersion = patchVersion;
    }

    public void archive() {
        this.archived = true;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getArenyzeKey() { return arenyzeKey; }
    public String getSeedKey() { return seedKey; }
    public String getCategory() { return category; }
    public EquipmentType getType() { return type; }
    public Set<ContestantClass> getContestantClasses() { return Set.copyOf(contestantClasses); }
    public WeaponStats getWeaponStats() { return weaponStats; }
    public GadgetStats getGadgetStats() { return gadgetStats; }
    public String getSource() { return source; }
    public String getPatchVersion() { return patchVersion; }
    public boolean isArchived() { return archived; }
}

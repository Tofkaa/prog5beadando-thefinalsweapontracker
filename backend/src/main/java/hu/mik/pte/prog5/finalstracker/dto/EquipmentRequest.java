package hu.mik.pte.prog5.finalstracker.dto;

import hu.mik.pte.prog5.finalstracker.model.ContestantClass;
import hu.mik.pte.prog5.finalstracker.model.EquipmentType;
import hu.mik.pte.prog5.finalstracker.model.GadgetStats;
import hu.mik.pte.prog5.finalstracker.model.WeaponStats;

import java.util.Set;

public record EquipmentRequest(EquipmentType type, String name, String category, Set<ContestantClass> contestantClasses,
                               String source, String patchVersion, WeaponStats weaponStats, GadgetStats gadgetStats) {}

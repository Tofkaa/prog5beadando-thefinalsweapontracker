package hu.mik.pte.prog5.finalstracker.model;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public record GadgetStats(Integer charges, BigDecimal cooldownSeconds, BigDecimal durationSeconds,
                          Integer gadgetAmmo, BigDecimal gadgetDamage, BigDecimal gadgetHealth) {
    public GadgetStats(Integer charges, BigDecimal cooldownSeconds, BigDecimal durationSeconds) {
        this(charges, cooldownSeconds, durationSeconds, null, null, null);
    }
}

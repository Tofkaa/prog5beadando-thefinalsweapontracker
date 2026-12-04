package hu.mik.pte.prog5.finalstracker.model;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public record WeaponStats(Integer bodyDamage, Integer magazineSize, BigDecimal reloadSeconds,
                          Integer headshotDamage, Integer fireRateRpm,
                          Integer falloffStartMeters, Integer falloffEndMeters, BigDecimal minimumDamageMultiplier) {}

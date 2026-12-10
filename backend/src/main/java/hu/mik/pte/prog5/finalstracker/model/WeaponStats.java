package hu.mik.pte.prog5.finalstracker.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;

import java.math.BigDecimal;

@Embeddable
public record WeaponStats(@Column(precision = 10, scale = 2) BigDecimal bodyDamage,
                          Integer magazineSize, BigDecimal reloadSeconds,
                          @Column(precision = 10, scale = 2) BigDecimal headshotDamage,
                          Integer fireRateRpm,
                          @Column(precision = 10, scale = 2) BigDecimal falloffStartMeters,
                          @Column(precision = 10, scale = 2) BigDecimal falloffEndMeters,
                          BigDecimal minimumDamageMultiplier) {}

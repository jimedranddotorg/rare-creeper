package com.jimedrand.rarecreeper.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RareCreeperConfigTest {

    @Test
    void defaults_areValidAndWithinLowEndStabilityExpectations() {
        RareCreeperConfig defaults = RareCreeperConfig.defaults();

        assertAll(
                () -> assertEquals(1, defaults.biomeSpawnWeight()),
                () -> assertEquals(1, defaults.maxPackSize()),
                () -> assertEquals(0.15, defaults.additionalSpawnPassChance(), 1e-9),
                () -> assertEquals(1, defaults.maxActiveCreepersPerPlayer()),
                () -> assertFalse(defaults.affectSpawners()),
                () -> assertTrue(defaults.affectStructureSpawns()),
                () -> assertTrue(defaults.preventBlockDestruction()),
                () -> assertTrue(defaults.reduceExplosionParticles()),
                () -> assertEquals(1.0, defaults.explosionDamageMultiplier(), 1e-9),
                () -> assertEquals(70, defaults.hostileMobCap()),
                () -> assertEquals(1, defaults.hostileSpawnIntervalTicks()),
                () -> assertEquals(128, defaults.maxHostileSpawnDistance()),
                () -> assertFalse(defaults.debugLogging())
        );
    }

    @Test
    void constructor_clampsOutOfRangeAndNaNValues() {
        RareCreeperConfig clamped = new RareCreeperConfig(
                500,
                0,
                Double.NaN,
                -99,
                true,
                false,
                true,
                false,
                9.5,
                999,
                0,
                4,
                true
        );

        assertAll(
                () -> assertEquals(100, clamped.biomeSpawnWeight()),
                () -> assertEquals(1, clamped.maxPackSize()),
                () -> assertEquals(0.0, clamped.additionalSpawnPassChance(), 1e-9),
                () -> assertEquals(-1, clamped.maxActiveCreepersPerPlayer()),
                () -> assertEquals(2.0, clamped.explosionDamageMultiplier(), 1e-9),
                () -> assertEquals(70, clamped.hostileMobCap()),
                () -> assertEquals(1, clamped.hostileSpawnIntervalTicks()),
                () -> assertEquals(24, clamped.maxHostileSpawnDistance())
        );
    }
}

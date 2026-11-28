package com.jimedrand.rarecreeper.policy;

import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpawnPolicyTest {

    @Test
    void directOrEggSpawns_alwaysBypassThrottling() {
        RareCreeperConfig zeroNatural = new RareCreeperConfig(
                0, 1, 0.0, 0, true, true, true, true, 1.0, 0, 20, 24, false
        );
        SpawnPolicy policy = new SpawnPolicy(zeroNatural);

        assertTrue(policy.shouldAllowCreeperSpawn(SpawnKind.DIRECT_OR_OTHER, 99, 1, 10000.0, () -> 0.99));
    }

    @Test
    void naturalSpawn_deniedWhenBiomeWeightIsZeroOrPassChanceIsZero() {
        RareCreeperConfig zeroWeight = new RareCreeperConfig(
                0, 1, 1.0, 5, false, true, true, true, 1.0, 70, 1, 128, false
        );
        SpawnPolicy policy = new SpawnPolicy(zeroWeight);

        assertFalse(policy.shouldAllowCreeperSpawn(SpawnKind.NATURAL, 0, 1, 900.0, () -> 0.0));
    }

    @Test
    void naturalSpawn_respectsActiveCreeperCapPerPlayer() {
        RareCreeperConfig config = new RareCreeperConfig(
                1, 1, 1.0, 2, false, true, true, true, 1.0, 70, 1, 128, false
        );
        SpawnPolicy policy = new SpawnPolicy(config);

        assertTrue(policy.shouldAllowCreeperSpawn(SpawnKind.NATURAL, 3, 2, 900.0, () -> 0.5));
        assertFalse(policy.shouldAllowCreeperSpawn(SpawnKind.NATURAL, 4, 2, 900.0, () -> 0.0));
    }

    @Test
    void naturalSpawn_respectsDistanceAndProbabilityThreshold() {
        RareCreeperConfig config = new RareCreeperConfig(
                1, 1, 0.20, 5, false, true, true, true, 1.0, 70, 1, 64, false
        );
        SpawnPolicy policy = new SpawnPolicy(config);

        assertFalse(policy.shouldAllowCreeperSpawn(SpawnKind.NATURAL, 0, 1, 65.0 * 65.0, () -> 0.0));
        assertTrue(policy.shouldAllowCreeperSpawn(SpawnKind.NATURAL, 0, 1, 64.0 * 64.0, () -> 0.19));
        assertFalse(policy.shouldAllowCreeperSpawn(SpawnKind.NATURAL, 0, 1, 64.0 * 64.0, () -> 0.20));
    }

    @Test
    void spawnerAndStructureFlags_followConfig() {
        RareCreeperConfig config = new RareCreeperConfig(
                1, 1, 0.0, 5, false, true, true, true, 1.0, 70, 1, 128, false
        );
        SpawnPolicy policy = new SpawnPolicy(config);

        assertTrue(policy.shouldAllowCreeperSpawn(SpawnKind.SPAWNER, 0, 1, 100.0, () -> 0.5));
        assertFalse(policy.shouldAllowCreeperSpawn(SpawnKind.STRUCTURE, 0, 1, 100.0, () -> 0.0));
    }

    @Test
    void hostileSpawnCycle_throttlesByInterval() {
        RareCreeperConfig config = new RareCreeperConfig(
                1, 1, 0.15, 1, false, true, true, true, 1.0, 35, 5, 64, false
        );
        SpawnPolicy policy = new SpawnPolicy(config);

        assertTrue(policy.shouldRunHostileSpawnCycle(0L));
        assertFalse(policy.shouldRunHostileSpawnCycle(1L));
        assertFalse(policy.shouldRunHostileSpawnCycle(4L));
        assertTrue(policy.shouldRunHostileSpawnCycle(5L));
    }
}

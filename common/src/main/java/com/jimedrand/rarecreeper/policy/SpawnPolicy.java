package com.jimedrand.rarecreeper.policy;

import com.jimedrand.rarecreeper.config.RareCreeperConfig;

import java.util.Objects;
import java.util.function.DoubleSupplier;

/**
 * Pure spawn decision rules shared by all modloaders.
 */
public final class SpawnPolicy {
    private final RareCreeperConfig config;

    public SpawnPolicy(RareCreeperConfig config) {
        this.config = Objects.requireNonNull(config, "config");
    }

    public boolean shouldThrottleSpawnKind(SpawnKind kind) {
        switch (kind) {
            case NATURAL:
                return true;
            case SPAWNER:
                return config.affectSpawners();
            case STRUCTURE:
                return config.affectStructureSpawns();
            case DIRECT_OR_OTHER:
            default:
                return false;
        }
    }

    public boolean shouldRunHostileSpawnCycle(long gameTimeTicks) {
        int interval = config.hostileSpawnIntervalTicks();
        if (interval <= 1) {
            return true;
        }
        return Math.floorMod(gameTimeTicks, interval) == 0L;
    }

    public boolean shouldAllowHostileDistance(double nearestPlayerDistSq) {
        int maxDistance = config.maxHostileSpawnDistance();
        if (maxDistance >= RareCreeperConfig.MAX_HOSTILE_SPAWN_DISTANCE) {
            return true;
        }
        if (nearestPlayerDistSq < 0.0) {
            return false;
        }
        double maxDistSq = (double) maxDistance * (double) maxDistance;
        return nearestPlayerDistSq <= maxDistSq;
    }

    public boolean shouldAllowCreeperSpawn(
            SpawnKind kind,
            int activeCreepersInDim,
            int playersInDim,
            double nearestPlayerDistSq,
            DoubleSupplier randomRoll
    ) {
        if (!shouldThrottleSpawnKind(kind)) {
            return true;
        }

        if (kind == SpawnKind.NATURAL) {
            if (config.biomeSpawnWeight() <= 0) {
                return false;
            }
            if (!shouldAllowHostileDistance(nearestPlayerDistSq)) {
                return false;
            }
        }

        int maxPerPlayer = config.maxActiveCreepersPerPlayer();
        if (maxPerPlayer >= 0) {
            int effectivePlayers = Math.max(1, playersInDim);
            long allowedTotal = (long) maxPerPlayer * (long) effectivePlayers;
            if (activeCreepersInDim >= allowedTotal) {
                return false;
            }
        }

        double passChance = config.additionalSpawnPassChance();
        if (passChance <= 0.0) {
            return false;
        }
        if (passChance >= 1.0) {
            return true;
        }
        return randomRoll.getAsDouble() < passChance;
    }
}

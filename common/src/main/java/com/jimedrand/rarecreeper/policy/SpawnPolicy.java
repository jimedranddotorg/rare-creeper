package com.jimedrand.rarecreeper.policy;

import com.jimedrand.rarecreeper.config.RareCreeperConfig;

import java.util.function.DoubleSupplier;

public final class SpawnPolicy {
    private final RareCreeperConfig config;

    public SpawnPolicy(RareCreeperConfig config) {
        this.config = config;
    }

    public boolean shouldThrottleSpawnKind(SpawnKind kind) {
        return switch (kind) {
            case NATURAL -> true;
            case SPAWNER -> config.affectSpawners();
            case STRUCTURE -> config.affectStructureSpawns();
            case DIRECT_OR_OTHER -> false;
        };
    }

    public boolean shouldAllowHostileDistance(double distanceSq) {
        int maxDist = config.maxHostileSpawnDistance();
        if (maxDist >= RareCreeperConfig.MAX_HOSTILE_SPAWN_DISTANCE) {
            return true;
        }
        return distanceSq <= (double) maxDist * (double) maxDist;
    }

    public boolean shouldRunHostileSpawnCycle(long gameTime) {
        int interval = config.hostileSpawnIntervalTicks();
        if (interval <= 1) {
            return true;
        }
        return Math.floorMod(gameTime, interval) == 0L;
    }

    public boolean shouldAllowCreeperSpawn(
            SpawnKind kind,
            int activeCreepersInDimension,
            int playerCountInDimension,
            double distanceSq,
            DoubleSupplier randomUnitSupplier
    ) {
        if (!shouldThrottleSpawnKind(kind)) {
            return true;
        }

        if (kind == SpawnKind.NATURAL && config.biomeSpawnWeight() <= 0) {
            return false;
        }

        double passChance = config.additionalSpawnPassChance();
        if (passChance <= 0.0) {
            return false;
        }

        if (kind == SpawnKind.NATURAL && distanceSq >= 0.0 && !shouldAllowHostileDistance(distanceSq)) {
            return false;
        }

        int maxPerPlayer = config.maxActiveCreepersPerPlayer();
        if (maxPerPlayer >= 0) {
            int effectiveCap = maxPerPlayer * Math.max(1, playerCountInDimension);
            if (activeCreepersInDimension >= effectiveCap) {
                return false;
            }
        }

        if (passChance >= 1.0) {
            return true;
        }
        return randomUnitSupplier.getAsDouble() < passChance;
    }
}

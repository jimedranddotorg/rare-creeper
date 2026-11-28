package com.jimedrand.rarecreeper.config;

import java.util.Objects;

/**
 * Immutable mod configuration shared across all modloader integrations.
 */
public final class RareCreeperConfig {
    public static final int VANILLA_BIOME_WEIGHT = 100;
    public static final int VANILLA_HOSTILE_MOB_CAP = 70;
    public static final int MIN_BIOME_WEIGHT = 0;
    public static final int MAX_BIOME_WEIGHT = 100;
    public static final int MIN_PACK_SIZE = 1;
    public static final int MAX_PACK_SIZE = 4;
    public static final int MIN_ACTIVE_CREEPERS_PER_PLAYER = -1;
    public static final int MAX_ACTIVE_CREEPERS_PER_PLAYER = 64;
    public static final int MIN_HOSTILE_SPAWN_INTERVAL = 1;
    public static final int MAX_HOSTILE_SPAWN_INTERVAL = 200;
    public static final int MIN_HOSTILE_SPAWN_DISTANCE = 24;
    public static final int MAX_HOSTILE_SPAWN_DISTANCE = 128;

    private final int biomeSpawnWeight;
    private final int maxPackSize;
    private final double additionalSpawnPassChance;
    private final int maxActiveCreepersPerPlayer;
    private final boolean affectSpawners;
    private final boolean affectStructureSpawns;
    private final boolean preventBlockDestruction;
    private final boolean reduceExplosionParticles;
    private final double explosionDamageMultiplier;
    private final int hostileMobCap;
    private final int hostileSpawnIntervalTicks;
    private final int maxHostileSpawnDistance;
    private final boolean debugLogging;

    public RareCreeperConfig(
            int biomeSpawnWeight,
            int maxPackSize,
            double additionalSpawnPassChance,
            int maxActiveCreepersPerPlayer,
            boolean affectSpawners,
            boolean affectStructureSpawns,
            boolean preventBlockDestruction,
            boolean reduceExplosionParticles,
            double explosionDamageMultiplier,
            int hostileMobCap,
            int hostileSpawnIntervalTicks,
            int maxHostileSpawnDistance,
            boolean debugLogging
    ) {
        this.biomeSpawnWeight = clampInt(biomeSpawnWeight, MIN_BIOME_WEIGHT, MAX_BIOME_WEIGHT);
        this.maxPackSize = clampInt(maxPackSize, MIN_PACK_SIZE, MAX_PACK_SIZE);
        this.additionalSpawnPassChance = clampDouble(additionalSpawnPassChance, 0.0, 1.0);
        this.maxActiveCreepersPerPlayer = clampInt(maxActiveCreepersPerPlayer, MIN_ACTIVE_CREEPERS_PER_PLAYER, MAX_ACTIVE_CREEPERS_PER_PLAYER);
        this.affectSpawners = affectSpawners;
        this.affectStructureSpawns = affectStructureSpawns;
        this.preventBlockDestruction = preventBlockDestruction;
        this.reduceExplosionParticles = reduceExplosionParticles;
        this.explosionDamageMultiplier = clampDouble(explosionDamageMultiplier, 0.0, 2.0);
        this.hostileMobCap = clampInt(hostileMobCap, 0, VANILLA_HOSTILE_MOB_CAP);
        this.hostileSpawnIntervalTicks = clampInt(hostileSpawnIntervalTicks, MIN_HOSTILE_SPAWN_INTERVAL, MAX_HOSTILE_SPAWN_INTERVAL);
        this.maxHostileSpawnDistance = clampInt(maxHostileSpawnDistance, MIN_HOSTILE_SPAWN_DISTANCE, MAX_HOSTILE_SPAWN_DISTANCE);
        this.debugLogging = debugLogging;
    }

    public static RareCreeperConfig defaults() {
        return new RareCreeperConfig(
                1,
                1,
                0.15,
                1,
                false,
                true,
                true,
                true,
                1.0,
                VANILLA_HOSTILE_MOB_CAP,
                1,
                128,
                false
        );
    }

    public int biomeSpawnWeight() {
        return biomeSpawnWeight;
    }

    public int maxPackSize() {
        return maxPackSize;
    }

    public double additionalSpawnPassChance() {
        return additionalSpawnPassChance;
    }

    public int maxActiveCreepersPerPlayer() {
        return maxActiveCreepersPerPlayer;
    }

    public boolean affectSpawners() {
        return affectSpawners;
    }

    public boolean affectStructureSpawns() {
        return affectStructureSpawns;
    }

    public boolean preventBlockDestruction() {
        return preventBlockDestruction;
    }

    public boolean reduceExplosionParticles() {
        return reduceExplosionParticles;
    }

    public double explosionDamageMultiplier() {
        return explosionDamageMultiplier;
    }

    public int hostileMobCap() {
        return hostileMobCap;
    }

    public int hostileSpawnIntervalTicks() {
        return hostileSpawnIntervalTicks;
    }

    public int maxHostileSpawnDistance() {
        return maxHostileSpawnDistance;
    }

    public boolean debugLogging() {
        return debugLogging;
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clampDouble(double value, double min, double max) {
        if (Double.isNaN(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RareCreeperConfig)) {
            return false;
        }
        RareCreeperConfig that = (RareCreeperConfig) o;
        return biomeSpawnWeight == that.biomeSpawnWeight
                && maxPackSize == that.maxPackSize
                && Double.compare(that.additionalSpawnPassChance, additionalSpawnPassChance) == 0
                && maxActiveCreepersPerPlayer == that.maxActiveCreepersPerPlayer
                && affectSpawners == that.affectSpawners
                && affectStructureSpawns == that.affectStructureSpawns
                && preventBlockDestruction == that.preventBlockDestruction
                && reduceExplosionParticles == that.reduceExplosionParticles
                && Double.compare(that.explosionDamageMultiplier, explosionDamageMultiplier) == 0
                && hostileMobCap == that.hostileMobCap
                && hostileSpawnIntervalTicks == that.hostileSpawnIntervalTicks
                && maxHostileSpawnDistance == that.maxHostileSpawnDistance
                && debugLogging == that.debugLogging;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                biomeSpawnWeight,
                maxPackSize,
                additionalSpawnPassChance,
                maxActiveCreepersPerPlayer,
                affectSpawners,
                affectStructureSpawns,
                preventBlockDestruction,
                reduceExplosionParticles,
                explosionDamageMultiplier,
                hostileMobCap,
                hostileSpawnIntervalTicks,
                maxHostileSpawnDistance,
                debugLogging
        );
    }

    @Override
    public String toString() {
        return "RareCreeperConfig["
                + "biomeSpawnWeight=" + biomeSpawnWeight
                + ", maxPackSize=" + maxPackSize
                + ", additionalSpawnPassChance=" + additionalSpawnPassChance
                + ", maxActiveCreepersPerPlayer=" + maxActiveCreepersPerPlayer
                + ", affectSpawners=" + affectSpawners
                + ", affectStructureSpawns=" + affectStructureSpawns
                + ", preventBlockDestruction=" + preventBlockDestruction
                + ", reduceExplosionParticles=" + reduceExplosionParticles
                + ", explosionDamageMultiplier=" + explosionDamageMultiplier
                + ", hostileMobCap=" + hostileMobCap
                + ", hostileSpawnIntervalTicks=" + hostileSpawnIntervalTicks
                + ", maxHostileSpawnDistance=" + maxHostileSpawnDistance
                + ", debugLogging=" + debugLogging
                + "]";
    }
}

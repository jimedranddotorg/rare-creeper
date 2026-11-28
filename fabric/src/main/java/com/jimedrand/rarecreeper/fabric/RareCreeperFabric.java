package com.jimedrand.rarecreeper.fabric;

import com.jimedrand.rarecreeper.RareCreeperConstants;
import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import com.jimedrand.rarecreeper.config.TomlConfigIO;
import com.jimedrand.rarecreeper.policy.CreeperTracker;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Path;

public final class RareCreeperFabric implements ModInitializer {
    public static final Logger LOGGER = LogManager.getLogger(RareCreeperConstants.MOD_ID);

    @Override
    public void onInitialize() {
        loadConfig();
        LOGGER.info("Initialized {} for LegacyFabric 1.7.10 (config: {})",
                RareCreeperConstants.MOD_NAME,
                RareCreeperRuntime.getConfig());
    }

    public static void loadConfig() {
        Path configPath = FabricLoader.getInstance()
                .getConfigDir()
                .resolve(RareCreeperConstants.CONFIG_FILE_NAME);
        try {
            RareCreeperConfig loaded = TomlConfigIO.loadOrCreate(configPath);
            RareCreeperRuntime.setConfig(loaded);
        } catch (IOException e) {
            LOGGER.warn("Failed to read/write {}, keeping current config", configPath, e);
        }
    }

    public static String dimensionId(World world) {
        return Integer.toString(world.dimension.dimensionType);
    }

    public static void resyncIfNeeded(World world) {
        String dimId = dimensionId(world);
        CreeperTracker tracker = RareCreeperRuntime.getTracker();
        if (tracker.needsResync(dimId, world.getLastUpdateTime())) {
            syncTracker(world, dimId, tracker);
        }
    }

    public static void syncTracker(World world, String dimId, CreeperTracker tracker) {
        int count = 0;
        for (Object obj : world.entities) {
            if (obj instanceof CreeperEntity) {
                count++;
            }
        }
        tracker.syncCount(dimId, count, world.getLastUpdateTime());
    }

    public static double nearestPlayerDistSq(World world, double x, double y, double z) {
        double best = -1.0;
        for (Object obj : world.playerEntities) {
            if (obj instanceof PlayerEntity) {
                PlayerEntity player = (PlayerEntity) obj;
                double distSq = player.squaredDistanceTo(x, y, z);
                if (best < 0.0 || distSq < best) {
                    best = distSq;
                }
            }
        }
        return best;
    }
}

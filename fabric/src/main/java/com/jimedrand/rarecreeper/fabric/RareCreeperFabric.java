package com.jimedrand.rarecreeper.fabric;

import com.jimedrand.rarecreeper.RareCreeperConstants;
import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import com.jimedrand.rarecreeper.config.TomlConfigIO;
import com.jimedrand.rarecreeper.policy.CreeperTracker;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

public final class RareCreeperFabric implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger(RareCreeperConstants.MOD_ID);

    @Override
    public void onInitialize() {
        loadConfig();
        LOGGER.info("Initialized {} for Fabric/Quilt (config: {})",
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

    public static void resyncIfNeeded(ServerLevel level) {
        String dimId = level.dimension().identifier().toString();
        CreeperTracker tracker = RareCreeperRuntime.getTracker();
        if (tracker.needsResync(dimId, level.getGameTime())) {
            syncTracker(level, dimId, tracker);
        }
    }

    public static void syncTracker(ServerLevel level, String dimId, CreeperTracker tracker) {
        int count = level.getEntities(EntityTypes.CREEPER, creeper -> true).size();
        tracker.syncCount(dimId, count, level.getGameTime());
    }
}

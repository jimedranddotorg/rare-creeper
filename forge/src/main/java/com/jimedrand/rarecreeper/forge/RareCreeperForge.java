package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.RareCreeperConstants;
import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(RareCreeperConstants.MOD_ID)
public final class RareCreeperForge {
    public static final Logger LOGGER = LogUtils.getLogger();

    public RareCreeperForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                ForgeConfigBridge.SPEC,
                RareCreeperConstants.CONFIG_FILE_NAME
        );
        modBus.addListener(this::onConfigLoad);
        modBus.addListener(this::onConfigReload);

        MinecraftForge.EVENT_BUS.register(ForgeSpawnEvents.class);
        LOGGER.info("Initialized {} for Forge 1.16.5.", RareCreeperConstants.MOD_NAME);
    }

    private void onConfigLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == ForgeConfigBridge.SPEC) {
            applyConfig();
        }
    }

    private void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == ForgeConfigBridge.SPEC) {
            applyConfig();
        }
    }

    private static void applyConfig() {
        RareCreeperRuntime.setConfig(ForgeConfigBridge.toConfig());
        ForgeHostileCapHelper.applyCap(RareCreeperRuntime.getConfig().hostileMobCap());
        LOGGER.info("Loaded config: {}", RareCreeperRuntime.getConfig());
    }
}

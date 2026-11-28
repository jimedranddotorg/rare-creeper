package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.RareCreeperConstants;
import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

@Mod(RareCreeperConstants.MOD_ID)
public final class RareCreeperForge {
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<Codec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, RareCreeperConstants.MOD_ID);

    static {
        BIOME_MODIFIER_SERIALIZERS.register("reduce_creeper_spawns", () -> CreeperBiomeModifier.CODEC);
    }

    @SuppressWarnings("removal")
    public RareCreeperForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        BIOME_MODIFIER_SERIALIZERS.register(modBus);

        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                ForgeConfigBridge.SPEC,
                RareCreeperConstants.CONFIG_FILE_NAME
        );
        modBus.addListener(this::onConfigLoad);
        modBus.addListener(this::onConfigReload);

        MinecraftForge.EVENT_BUS.register(ForgeSpawnEvents.class);
        LOGGER.info("Initialized {} for 1.20.1 (Forge/NeoForge compatible).", RareCreeperConstants.MOD_NAME);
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
        MobCategory.MONSTER.max = RareCreeperRuntime.getConfig().hostileMobCap();
        LOGGER.info("Loaded config: {}", RareCreeperRuntime.getConfig());
    }
}

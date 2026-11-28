package com.jimedrand.rarecreeper.neoforge;

import com.jimedrand.rarecreeper.RareCreeperConstants;
import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

@Mod(RareCreeperConstants.MOD_ID)
public final class RareCreeperNeoForge {
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, RareCreeperConstants.MOD_ID);

    static {
        BIOME_MODIFIER_SERIALIZERS.register("reduce_creeper_spawns", () -> CreeperBiomeModifier.CODEC);
    }

    public RareCreeperNeoForge(IEventBus modBus, ModContainer container) {
        BIOME_MODIFIER_SERIALIZERS.register(modBus);
        container.registerConfig(
                ModConfig.Type.COMMON,
                NeoForgeConfigBridge.SPEC,
                RareCreeperConstants.CONFIG_FILE_NAME
        );
        modBus.addListener(this::onConfigLoad);
        modBus.addListener(this::onConfigReload);

        NeoForge.EVENT_BUS.register(NeoForgeSpawnEvents.class);
        LOGGER.info("Initialized {} for NeoForge 1.21.1.", RareCreeperConstants.MOD_NAME);
    }

    private void onConfigLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == NeoForgeConfigBridge.SPEC) {
            applyConfig();
        }
    }

    private void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == NeoForgeConfigBridge.SPEC) {
            applyConfig();
        }
    }

    private static void applyConfig() {
        RareCreeperRuntime.setConfig(NeoForgeConfigBridge.toConfig());
        MobCategory.MONSTER.max = RareCreeperRuntime.getConfig().hostileMobCap();
        LOGGER.info("Loaded config: {}", RareCreeperRuntime.getConfig());
    }
}

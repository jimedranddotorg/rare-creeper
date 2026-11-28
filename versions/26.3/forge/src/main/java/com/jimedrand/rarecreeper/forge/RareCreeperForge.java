package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.RareCreeperConstants;
import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.eventbus.api.bus.BusGroup;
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

    private static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, RareCreeperConstants.MOD_ID);

    static {
        BIOME_MODIFIER_SERIALIZERS.register("reduce_creeper_spawns", () -> CreeperBiomeModifier.CODEC);
    }

    public RareCreeperForge(FMLJavaModLoadingContext context) {
        BusGroup modBusGroup = context.getModBusGroup();
        BIOME_MODIFIER_SERIALIZERS.register(modBusGroup);

        context.registerConfig(
                ModConfig.Type.COMMON,
                ForgeConfigBridge.SPEC,
                RareCreeperConstants.CONFIG_FILE_NAME
        );
        ModConfigEvent.Loading.getBus(modBusGroup).addListener(this::onConfigLoad);
        ModConfigEvent.Reloading.getBus(modBusGroup).addListener(this::onConfigReload);

        ForgeSpawnEvents.register();
        LOGGER.info("Initialized {} for Forge 26.3.", RareCreeperConstants.MOD_NAME);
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

package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.RareCreeperConstants;
import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import org.apache.logging.log4j.Logger;

import java.util.List;

@Mod(
        modid = RareCreeperConstants.MOD_ID,
        name = RareCreeperConstants.MOD_NAME,
        version = "2.0.0",
        acceptableRemoteVersions = "*"
)
public final class RareCreeperForge {
    public static Logger logger;

    @Mod.EventHandler
    public void onPreInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        ForgeConfigBridge.init(event.getSuggestedConfigurationFile());
        MinecraftForge.EVENT_BUS.register(new ForgeSpawnEvents());
        logger.info("Initialized {} for Forge 1.12.2.", RareCreeperConstants.MOD_NAME);
    }

    @Mod.EventHandler
    public void onPostInit(FMLPostInitializationEvent event) {
        RareCreeperConfig config = RareCreeperRuntime.getConfig();
        int targetWeight = config.biomeSpawnWeight();
        int maxPack = config.maxPackSize();
        for (Biome biome : Biome.REGISTRY) {
            List<Biome.SpawnListEntry> monsters = biome.getSpawnableList(EnumCreatureType.MONSTER);
            if (monsters == null || monsters.isEmpty()) {
                continue;
            }
            for (int i = monsters.size() - 1; i >= 0; i--) {
                Biome.SpawnListEntry entry = monsters.get(i);
                if (entry.entityClass == EntityCreeper.class) {
                    if (targetWeight <= 0) {
                        monsters.remove(i);
                    } else {
                        entry.itemWeight = targetWeight;
                        entry.minGroupCount = Math.max(1, Math.min(entry.minGroupCount, maxPack));
                        entry.maxGroupCount = Math.max(entry.minGroupCount, Math.min(entry.maxGroupCount, maxPack));
                    }
                }
            }
        }
    }

    @Mod.EventHandler
    public void onServerStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new RareCreeperCommand());
    }

    public static void applyHostileCap(int hostileMobCap) {
        EnumCreatureType.MONSTER.maxNumberOfCreature = hostileMobCap;
    }
}

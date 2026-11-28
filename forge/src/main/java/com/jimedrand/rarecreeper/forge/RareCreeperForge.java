package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.RareCreeperConstants;
import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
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
        ForgeSpawnEvents events = new ForgeSpawnEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
        logger.info("Initialized {} for Forge 1.7.10.", RareCreeperConstants.MOD_NAME);
    }

    @Mod.EventHandler
    public void onPostInit(FMLPostInitializationEvent event) {
        RareCreeperConfig config = RareCreeperRuntime.getConfig();
        int targetWeight = config.biomeSpawnWeight();
        int maxPack = config.maxPackSize();
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) {
                continue;
            }
            @SuppressWarnings("unchecked")
            List<BiomeGenBase.SpawnListEntry> monsters = biome.getSpawnableList(EnumCreatureType.monster);
            if (monsters == null || monsters.isEmpty()) {
                continue;
            }
            for (int i = monsters.size() - 1; i >= 0; i--) {
                BiomeGenBase.SpawnListEntry entry = monsters.get(i);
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
        EnumCreatureType.monster.maxNumberOfCreature = hostileMobCap;
    }
}

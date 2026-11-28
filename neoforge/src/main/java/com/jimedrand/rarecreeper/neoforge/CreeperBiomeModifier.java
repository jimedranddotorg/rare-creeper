package com.jimedrand.rarecreeper.neoforge;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

import java.util.List;

public final class CreeperBiomeModifier implements BiomeModifier {
    public static final CreeperBiomeModifier INSTANCE = new CreeperBiomeModifier();
    public static final MapCodec<CreeperBiomeModifier> CODEC = MapCodec.unit(INSTANCE);

    private CreeperBiomeModifier() {
    }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.MODIFY) {
            return;
        }
        RareCreeperConfig config = RareCreeperRuntime.getConfig();
        List<MobSpawnSettings.SpawnerData> monsters = builder.getMobSpawnSettings().getSpawner(MobCategory.MONSTER);
        if (monsters.isEmpty()) {
            return;
        }

        int targetWeight = config.biomeSpawnWeight();
        int maxPack = config.maxPackSize();
        for (int i = monsters.size() - 1; i >= 0; i--) {
            MobSpawnSettings.SpawnerData data = monsters.get(i);
            if (data.type == EntityType.CREEPER) {
                if (targetWeight <= 0) {
                    monsters.remove(i);
                } else {
                    int minCount = Math.max(1, Math.min(data.minCount, maxPack));
                    int maxCount = Math.max(1, Math.min(data.maxCount, maxPack));
                    monsters.set(i, new MobSpawnSettings.SpawnerData(
                            EntityType.CREEPER,
                            targetWeight,
                            minCount,
                            maxCount
                    ));
                }
            }
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}

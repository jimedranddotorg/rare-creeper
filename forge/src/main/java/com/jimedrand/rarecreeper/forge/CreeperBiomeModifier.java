package com.jimedrand.rarecreeper.forge;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.modifier.MobSpawnSettingsModifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.MobSpawnSettingsBuilder;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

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
        EnvironmentAttributeMap.Entry<?, ?> attrEntry =
                builder.attributes().entries.get(EnvironmentAttributes.NATURAL_MOB_SPAWNS);
        if (attrEntry == null
                || attrEntry.modifier() != MobSpawnSettingsModifier.overlay()
                || !(attrEntry.argument() instanceof MobSpawnSettings current)) {
            return;
        }

        MobSpawnSettingsBuilder spawnBuilder = new MobSpawnSettingsBuilder(current);
        List<Weighted<MobSpawnSettings.SpawnerData>> existing =
                spawnBuilder.getSpawner(MobCategory.MONSTER).build().unwrap();
        if (existing.isEmpty()) {
            return;
        }

        boolean hasCreeper = false;
        for (Weighted<MobSpawnSettings.SpawnerData> entry : existing) {
            if (entry.value().type() == EntityTypes.CREEPER) {
                hasCreeper = true;
                break;
            }
        }
        if (!hasCreeper) {
            return;
        }

        RareCreeperConfig config = RareCreeperRuntime.getConfig();
        int targetWeight = config.biomeSpawnWeight();
        int maxPack = config.maxPackSize();
        WeightedList.Builder<MobSpawnSettings.SpawnerData> rewritten = WeightedList.builder();

        for (Weighted<MobSpawnSettings.SpawnerData> entry : existing) {
            MobSpawnSettings.SpawnerData data = entry.value();
            if (data.type() != EntityTypes.CREEPER) {
                rewritten.add(data, entry.weight());
            } else if (targetWeight > 0) {
                int minCount = Math.max(1, Math.min(data.count().minInclusive(), maxPack));
                int maxCount = Math.max(minCount, Math.min(data.count().maxInclusive(), maxPack));
                IntProvider count = minCount == maxCount
                        ? ConstantInt.of(minCount)
                        : UniformInt.of(minCount, maxCount);
                rewritten.add(new MobSpawnSettings.SpawnerData(EntityTypes.CREEPER, count), targetWeight);
            }
        }

        spawnBuilder.noSpawns(MobCategory.MONSTER);
        spawnBuilder.addAllSpawns(MobCategory.MONSTER, rewritten.build());
        builder.attributes().modify(
                EnvironmentAttributes.NATURAL_MOB_SPAWNS,
                MobSpawnSettingsModifier.overlay(),
                spawnBuilder.build()
        );
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}

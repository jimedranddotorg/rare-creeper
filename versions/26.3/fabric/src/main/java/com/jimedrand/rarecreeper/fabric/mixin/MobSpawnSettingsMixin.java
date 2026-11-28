package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import com.jimedrand.rarecreeper.config.RareCreeperConfig;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Mixin(MobSpawnSettings.class)
public abstract class MobSpawnSettingsMixin {
    @ModifyArg(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/google/common/collect/ImmutableMap;copyOf(Ljava/util/Map;)Lcom/google/common/collect/ImmutableMap;",
                    ordinal = 0
            ),
            index = 0
    )
    private Map<MobCategory, WeightedList<MobSpawnSettings.SpawnerData>> rareCreeper$rewriteSpawnerWeights(
            Map<MobCategory, WeightedList<MobSpawnSettings.SpawnerData>> spawners
    ) {
        WeightedList<MobSpawnSettings.SpawnerData> monsters = spawners.get(MobCategory.MONSTER);
        if (monsters == null || monsters.isEmpty()) {
            return spawners;
        }

        List<Weighted<MobSpawnSettings.SpawnerData>> original = monsters.unwrap();
        boolean hasCreeper = false;
        for (Weighted<MobSpawnSettings.SpawnerData> entry : original) {
            if (entry.value().type() == EntityTypes.CREEPER) {
                hasCreeper = true;
                break;
            }
        }
        if (!hasCreeper) {
            return spawners;
        }

        RareCreeperConfig config = RareCreeperRuntime.getConfig();
        int targetWeight = config.biomeSpawnWeight();
        int maxPack = config.maxPackSize();

        WeightedList.Builder<MobSpawnSettings.SpawnerData> updated = WeightedList.builder();
        for (Weighted<MobSpawnSettings.SpawnerData> entry : original) {
            MobSpawnSettings.SpawnerData data = entry.value();
            if (data.type() != EntityTypes.CREEPER) {
                updated.add(data, entry.weight());
            } else if (targetWeight > 0) {
                int minCount = Math.max(1, Math.min(data.count().minInclusive(), maxPack));
                int maxCount = Math.max(minCount, Math.min(data.count().maxInclusive(), maxPack));
                IntProvider count = minCount == maxCount
                        ? ConstantInt.of(minCount)
                        : UniformInt.of(minCount, maxCount);
                updated.add(new MobSpawnSettings.SpawnerData(EntityTypes.CREEPER, count), targetWeight);
            }
        }

        EnumMap<MobCategory, WeightedList<MobSpawnSettings.SpawnerData>> copy = new EnumMap<>(MobCategory.class);
        copy.putAll(spawners);
        copy.put(MobCategory.MONSTER, updated.build());
        return copy;
    }
}

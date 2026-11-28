package com.jimedrand.rarecreeper.neoforge;

import net.minecraft.world.entity.MobCategory;

public final class NeoForgeHostileCapHelper {
    private NeoForgeHostileCapHelper() {
    }

    public static void applyCap(int hostileMobCap) {
        MobCategory.MONSTER.max = hostileMobCap;
    }
}

package com.jimedrand.rarecreeper.forge;

import net.minecraft.world.entity.MobCategory;

public final class ForgeHostileCapHelper {
    private ForgeHostileCapHelper() {
    }

    public static void applyCap(int hostileMobCap) {
        MobCategory.MONSTER.max = hostileMobCap;
    }
}

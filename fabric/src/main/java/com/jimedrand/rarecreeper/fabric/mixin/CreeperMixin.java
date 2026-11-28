package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Creeper.class)
public abstract class CreeperMixin {
    @ModifyArg(
            method = "explodeCreeper",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;DDDFLnet/minecraft/world/level/Explosion$BlockInteraction;)Lnet/minecraft/world/level/Explosion;"
            ),
            index = 4
    )
    private float rareCreeper$scaleRadius(float radius) {
        return RareCreeperRuntime.getExplosionPolicy().scaleRadius(radius);
    }

    @ModifyArg(
            method = "explodeCreeper",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;DDDFLnet/minecraft/world/level/Explosion$BlockInteraction;)Lnet/minecraft/world/level/Explosion;"
            ),
            index = 5
    )
    private Explosion.BlockInteraction rareCreeper$preventBlockDestruction(Explosion.BlockInteraction interaction) {
        if (RareCreeperRuntime.getExplosionPolicy().shouldPreventBlockDestruction()) {
            RareCreeperRuntime.getStats().recordExplosionProtected();
            return Explosion.BlockInteraction.NONE;
        }
        return interaction;
    }
}

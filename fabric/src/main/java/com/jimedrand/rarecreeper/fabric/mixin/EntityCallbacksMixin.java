package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.server.level.ServerLevel$EntityCallbacks")
public abstract class EntityCallbacksMixin {
    @Inject(method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
    private void rareCreeper$onCreeperAdded(Entity entity, CallbackInfo ci) {
        if (entity instanceof Creeper && entity.getLevel() instanceof ServerLevel serverLevel) {
            RareCreeperRuntime.getTracker().onCreeperAdded(serverLevel.dimension().location().toString());
        }
    }

    @Inject(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
    private void rareCreeper$onCreeperRemoved(Entity entity, CallbackInfo ci) {
        if (entity instanceof Creeper && entity.getLevel() instanceof ServerLevel serverLevel) {
            RareCreeperRuntime.getTracker().onCreeperRemoved(serverLevel.dimension().location().toString());
        }
    }
}

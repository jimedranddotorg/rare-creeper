package com.jimedrand.rarecreeper.fabric.mixin;

import com.jimedrand.rarecreeper.RareCreeperRuntime;
import net.minecraft.entity.EntityCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityCategory.class)
public abstract class EntityCategoryMixin {
    @Inject(method = "getSpawnCap", at = @At("RETURN"), cancellable = true)
    private void rareCreeper$overrideMonsterCap(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this == EntityCategory.MONSTER) {
            cir.setReturnValue(RareCreeperRuntime.getConfig().hostileMobCap());
        }
    }
}

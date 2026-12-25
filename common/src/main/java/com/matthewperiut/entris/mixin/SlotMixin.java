package com.matthewperiut.entris.mixin;

import com.matthewperiut.entris.SlotLock;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public class SlotMixin implements SlotLock {
    @Unique
    private boolean entris$hidden;
    @Unique
    private boolean entris$locked;

    @Override
    public void entris$setActive(boolean active) {
        entris$hidden = !active;
    }

    @Override
    public void entris$setLocked(boolean locked) {
        entris$locked = locked;
    }

    @Inject(method = "isActive", at = @At("HEAD"), cancellable = true)
    private void entris$isActive(CallbackInfoReturnable<Boolean> cir) {
        if (entris$hidden)
            cir.setReturnValue(false);
    }

    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void entris$mayPickup(CallbackInfoReturnable<Boolean> cir) {
        if (entris$locked)
            cir.setReturnValue(false);
    }
}

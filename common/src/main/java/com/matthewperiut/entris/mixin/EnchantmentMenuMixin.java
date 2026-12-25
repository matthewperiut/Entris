package com.matthewperiut.entris.mixin;

import com.matthewperiut.entris.Entris;
import com.matthewperiut.entris.EntrisConfig;
import com.matthewperiut.entris.EntrisServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentMenu.class)
public class EnchantmentMenuMixin {
    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true)
    private void entris$vanillaEnchanting(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
        boolean blocked = player.level().isClientSide()
                ? Entris.clientEntrisActive
                : !EntrisConfig.load().allowNormalEnchanting() || EntrisServer.inGame(player);
        if (blocked)
            cir.setReturnValue(false);
    }
}

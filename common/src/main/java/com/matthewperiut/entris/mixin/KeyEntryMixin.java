package com.matthewperiut.entris.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Entris keys only work inside the enchanting screen, so sharing a key with movement is not a conflict. */
@Mixin(KeyBindsList.KeyEntry.class)
public class KeyEntryMixin {
    @Shadow
    private boolean hasCollision;
    @Shadow
    @Final
    private Button changeButton;
    @Shadow
    @Final
    private KeyMapping key;

    @Inject(method = "refreshEntry", at = @At("TAIL"))
    private void entris$hideCollision(CallbackInfo ci) {
        if (hasCollision && key.getName().startsWith("key.entris.")) {
            hasCollision = false;
            changeButton.setMessage(Component.literal(key.getTranslatedKeyMessage().getString()).withStyle(ChatFormatting.WHITE));
            changeButton.setTooltip(null);
        }
    }
}

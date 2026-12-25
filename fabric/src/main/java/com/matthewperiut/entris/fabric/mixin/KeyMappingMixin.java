package com.matthewperiut.entris.fabric.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Map;

/**
 * Entris keys are only read inside the enchanting screen, so they stay out of the one-key-one-binding
 * lookup and cannot take a key away from movement.
 */
@Mixin(KeyMapping.class)
public class KeyMappingMixin {
    @Redirect(method = {"<init>(Ljava/lang/String;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V", "resetMapping"},
            at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object entris$skipLookup(Map<Object, Object> map, Object key, Object value) {
        if (value instanceof KeyMapping mapping && mapping.getName().startsWith("key.entris."))
            return null;
        return map.put(key, value);
    }
}

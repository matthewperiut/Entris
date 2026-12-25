package com.matthewperiut.entris;

import net.minecraft.resources.ResourceLocation;

import java.nio.file.Path;

public class Entris {
    public static final String MOD_ID = "entris";

    /** Client side: true while the enchanting screen shows Entris rather than the vanilla options. */
    public static boolean clientEntrisActive;

    public static void init(Path configDir) {
        EntrisConfig.init(configDir);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}

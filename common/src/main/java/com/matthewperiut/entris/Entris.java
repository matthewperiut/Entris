package com.matthewperiut.entris;

import net.minecraft.resources.Identifier;

import java.nio.file.Path;

public class Entris {
    public static final String MOD_ID = "entris";

    /** Client side: true while the enchanting screen shows Entris rather than the vanilla options. */
    public static boolean clientEntrisActive;

    public static void init(Path configDir) {
        EntrisConfig.init(configDir);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}

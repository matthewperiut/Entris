package com.matthewperiut.entris;

import com.matthewperiut.entris.client.EntrisScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

public class EntrisClient {
    /** Last settings received from the server. */
    public static Payloads.Config config = EntrisConfig.DEFAULTS;

    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Entris.id("entris"));
    public static final List<KeyMapping> KEYS = new ArrayList<>();

    public static final KeyMapping LEFT = key("left", InputConstants.KEY_LEFT);
    public static final KeyMapping RIGHT = key("right", InputConstants.KEY_RIGHT);
    public static final KeyMapping DOWN = key("down", InputConstants.KEY_DOWN);
    public static final KeyMapping UP = key("up", InputConstants.KEY_UP);
    public static final KeyMapping HOLD = key("hold", InputConstants.KEY_C);
    public static final KeyMapping HARD_DROP = key("hard_drop", InputConstants.KEY_SPACE);
    public static final KeyMapping ROTATE_RIGHT = key("right_rotate", InputConstants.KEY_X);
    public static final KeyMapping ROTATE_LEFT = key("left_rotate", InputConstants.KEY_Z);

    private static KeyMapping key(String name, int code) {
        KeyMapping mapping = new KeyMapping("key.entris." + name, InputConstants.Type.KEYBOARD, code, CATEGORY);
        KEYS.add(mapping);
        return mapping;
    }

    public static void send(CustomPacketPayload payload) {
        Minecraft.getInstance().getConnection().send(new ServerboundCustomPayloadPacket(payload));
    }

    private static EntrisScreen screen() {
        return Minecraft.getInstance().gui.screen() instanceof EntrisScreen screen ? screen : null;
    }

    public static void receive(Payloads.Config received) {
        config = received;
    }

    public static void receive(Payloads.Allow payload) {
        EntrisScreen screen = screen();
        if (screen != null)
            screen.entris$allow(payload.allow());
    }

    public static void receive(Payloads.Score payload) {
        EntrisScreen screen = screen();
        if (screen != null)
            screen.entris$score(payload.score());
    }
}

package com.matthewperiut.entris;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class Payloads {
    public interface Message {
        ResourceLocation id();

        void write(FriendlyByteBuf buf);
    }

    /** Set by the loader. */
    public static BiConsumer<ServerPlayer, Message> toClient;
    /** Set by the loader. */
    public static Consumer<Message> toServer;

    /** S2C: server settings, sent just before the enchanting screen opens. */
    public record Config(int pointsPerEnchant, int secondsPerLevel, boolean allowNormalEnchanting,
                         String disabledEnchantments) implements Message {
        public static final ResourceLocation ID = Entris.id("config");

        public static Config read(FriendlyByteBuf buf) {
            return new Config(buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readUtf());
        }

        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(pointsPerEnchant);
            buf.writeVarInt(secondsPerLevel);
            buf.writeBoolean(allowNormalEnchanting);
            buf.writeUtf(disabledEnchantments);
        }

        public ResourceLocation id() {
            return ID;
        }
    }

    /** C2S: start a game for this many levels. */
    public record Start(int levels) implements Message {
        public static final ResourceLocation ID = Entris.id("start");

        public static Start read(FriendlyByteBuf buf) {
            return new Start(buf.readVarInt());
        }

        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(levels);
        }

        public ResourceLocation id() {
            return ID;
        }
    }

    /** S2C: whether the server accepted the request. False closes the screen. */
    public record Allow(boolean allow) implements Message {
        public static final ResourceLocation ID = Entris.id("allow");

        public static Allow read(FriendlyByteBuf buf) {
            return new Allow(buf.readBoolean());
        }

        public void write(FriendlyByteBuf buf) {
            buf.writeBoolean(allow);
        }

        public ResourceLocation id() {
            return ID;
        }
    }

    /** C2S: the game ended. */
    public record Finish(int score) implements Message {
        public static final ResourceLocation ID = Entris.id("finish");

        public static Finish read(FriendlyByteBuf buf) {
            return new Finish(buf.readVarInt());
        }

        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(score);
        }

        public ResourceLocation id() {
            return ID;
        }
    }

    /** S2C: score accepted, pick enchantments. */
    public record Score(int score) implements Message {
        public static final ResourceLocation ID = Entris.id("score");

        public static Score read(FriendlyByteBuf buf) {
            return new Score(buf.readVarInt());
        }

        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(score);
        }

        public ResourceLocation id() {
            return ID;
        }
    }

    /** C2S: chosen enchantments as "namespace:path level". */
    public record Enchant(List<String> enchantments) implements Message {
        public static final ResourceLocation ID = Entris.id("enchant");

        public static Enchant read(FriendlyByteBuf buf) {
            int size = Math.min(buf.readVarInt(), 256);
            List<String> list = new ArrayList<>();
            for (int i = 0; i < size; i++)
                list.add(buf.readUtf(256));
            return new Enchant(list);
        }

        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(enchantments.size());
            enchantments.forEach(buf::writeUtf);
        }

        public ResourceLocation id() {
            return ID;
        }
    }
}

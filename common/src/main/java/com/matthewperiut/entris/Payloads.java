package com.matthewperiut.entris;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public class Payloads {
    /** S2C: server settings, sent just before the enchanting screen opens. */
    public record Config(int pointsPerEnchant, int secondsPerLevel, boolean allowNormalEnchanting,
                         String disabledEnchantments) implements CustomPacketPayload {
        public static final Type<Config> TYPE = create("config");
        public static final StreamCodec<ByteBuf, Config> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Config::pointsPerEnchant,
                ByteBufCodecs.VAR_INT, Config::secondsPerLevel,
                ByteBufCodecs.BOOL, Config::allowNormalEnchanting,
                ByteBufCodecs.STRING_UTF8, Config::disabledEnchantments,
                Config::new);

        public Type<Config> type() {
            return TYPE;
        }
    }

    /** C2S: start a game for this many levels. */
    public record Start(int levels) implements CustomPacketPayload {
        public static final Type<Start> TYPE = create("start");
        public static final StreamCodec<ByteBuf, Start> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Start::levels, Start::new);

        public Type<Start> type() {
            return TYPE;
        }
    }

    /** S2C: whether the server accepted the request. False closes the screen. */
    public record Allow(boolean allow) implements CustomPacketPayload {
        public static final Type<Allow> TYPE = create("allow");
        public static final StreamCodec<ByteBuf, Allow> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Allow::allow, Allow::new);

        public Type<Allow> type() {
            return TYPE;
        }
    }

    /** C2S: the game ended. */
    public record Finish(int score) implements CustomPacketPayload {
        public static final Type<Finish> TYPE = create("finish");
        public static final StreamCodec<ByteBuf, Finish> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Finish::score, Finish::new);

        public Type<Finish> type() {
            return TYPE;
        }
    }

    /** S2C: score accepted, pick enchantments. */
    public record Score(int score) implements CustomPacketPayload {
        public static final Type<Score> TYPE = create("score");
        public static final StreamCodec<ByteBuf, Score> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Score::score, Score::new);

        public Type<Score> type() {
            return TYPE;
        }
    }

    /** C2S: chosen enchantments as "namespace:path level". */
    public record Enchant(List<String> enchantments) implements CustomPacketPayload {
        public static final Type<Enchant> TYPE = create("enchant");
        public static final StreamCodec<ByteBuf, Enchant> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(256)), Enchant::enchantments, Enchant::new);

        public Type<Enchant> type() {
            return TYPE;
        }
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> create(String path) {
        return new CustomPacketPayload.Type<>(Entris.id(path));
    }
}

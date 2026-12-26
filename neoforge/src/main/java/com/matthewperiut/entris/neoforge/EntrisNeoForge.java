package com.matthewperiut.entris.neoforge;

import com.matthewperiut.entris.Entris;
import com.matthewperiut.entris.EntrisClient;
import com.matthewperiut.entris.EntrisServer;
import com.matthewperiut.entris.Payloads;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.BiConsumer;
import java.util.function.Function;

@Mod(Entris.MOD_ID)
public class EntrisNeoForge {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            Entris.id("main"), () -> "2", "2"::equals, "2"::equals);
    private static int nextId;

    public EntrisNeoForge() {
        Entris.init(FMLPaths.CONFIGDIR.get());
        Payloads.toClient = (player, message) -> CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
        Payloads.toServer = CHANNEL::sendToServer;

        register(Payloads.Config.class, Payloads.Config::read, (payload, player) -> EntrisClient.receive(payload));
        register(Payloads.Allow.class, Payloads.Allow::read, (payload, player) -> EntrisClient.receive(payload));
        register(Payloads.Score.class, Payloads.Score::read, (payload, player) -> EntrisClient.receive(payload));
        register(Payloads.Start.class, Payloads.Start::read, (payload, player) -> EntrisServer.start(player, payload.levels()));
        register(Payloads.Finish.class, Payloads.Finish::read, (payload, player) -> EntrisServer.finish(player, payload.score()));
        register(Payloads.Enchant.class, Payloads.Enchant::read, (payload, player) -> EntrisServer.enchant(player, payload.enchantments()));

        if (FMLEnvironment.dist == Dist.CLIENT)
            EntrisNeoForgeClient.register(FMLJavaModLoadingContext.get().getModEventBus());
    }

    /** The player is the sender on the server and null on the client. */
    private static <T extends Payloads.Message> void register(Class<T> type, Function<FriendlyByteBuf, T> read,
                                                              BiConsumer<T, ServerPlayer> handle) {
        CHANNEL.registerMessage(nextId++, type, Payloads.Message::write, read, (payload, context) -> {
            context.get().enqueueWork(() -> handle.accept(payload, context.get().getSender()));
            context.get().setPacketHandled(true);
        });
    }
}

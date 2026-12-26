package com.matthewperiut.entris.fabric;

import com.matthewperiut.entris.Entris;
import com.matthewperiut.entris.EntrisServer;
import com.matthewperiut.entris.Payloads;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.FriendlyByteBuf;

public class EntrisFabric implements ModInitializer {
    static FriendlyByteBuf encode(Payloads.Message message) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        message.write(buf);
        return buf;
    }

    @Override
    public void onInitialize() {
        Entris.init(FabricLoader.getInstance().getConfigDir());
        Payloads.toClient = (player, message) -> ServerPlayNetworking.send(player, message.id(), encode(message));

        ServerPlayNetworking.registerGlobalReceiver(Payloads.Start.ID, (server, player, handler, buf, sender) -> {
            Payloads.Start payload = Payloads.Start.read(buf);
            server.execute(() -> EntrisServer.start(player, payload.levels()));
        });
        ServerPlayNetworking.registerGlobalReceiver(Payloads.Finish.ID, (server, player, handler, buf, sender) -> {
            Payloads.Finish payload = Payloads.Finish.read(buf);
            server.execute(() -> EntrisServer.finish(player, payload.score()));
        });
        ServerPlayNetworking.registerGlobalReceiver(Payloads.Enchant.ID, (server, player, handler, buf, sender) -> {
            Payloads.Enchant payload = Payloads.Enchant.read(buf);
            server.execute(() -> EntrisServer.enchant(player, payload.enchantments()));
        });
    }
}

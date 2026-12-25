package com.matthewperiut.entris.fabric;

import com.matthewperiut.entris.Entris;
import com.matthewperiut.entris.EntrisServer;
import com.matthewperiut.entris.Payloads;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

public class EntrisFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Entris.init(FabricLoader.getInstance().getConfigDir());

        PayloadTypeRegistry.clientboundPlay().register(Payloads.Config.TYPE, Payloads.Config.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(Payloads.Allow.TYPE, Payloads.Allow.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(Payloads.Score.TYPE, Payloads.Score.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Payloads.Start.TYPE, Payloads.Start.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Payloads.Finish.TYPE, Payloads.Finish.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Payloads.Enchant.TYPE, Payloads.Enchant.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(Payloads.Start.TYPE, (payload, context) ->
                context.server().execute(() -> EntrisServer.start(context.player(), payload.levels())));
        ServerPlayNetworking.registerGlobalReceiver(Payloads.Finish.TYPE, (payload, context) ->
                context.server().execute(() -> EntrisServer.finish(context.player(), payload.score())));
        ServerPlayNetworking.registerGlobalReceiver(Payloads.Enchant.TYPE, (payload, context) ->
                context.server().execute(() -> EntrisServer.enchant(context.player(), payload.enchantments())));
    }
}

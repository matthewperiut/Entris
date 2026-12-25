package com.matthewperiut.entris.neoforge;

import com.matthewperiut.entris.Entris;
import com.matthewperiut.entris.EntrisClient;
import com.matthewperiut.entris.EntrisServer;
import com.matthewperiut.entris.Payloads;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(Entris.MOD_ID)
public class EntrisNeoForge {
    public EntrisNeoForge(IEventBus modEventBus) {
        Entris.init(FMLPaths.CONFIGDIR.get());
        modEventBus.addListener(EntrisNeoForge::registerPayloads);
        if (FMLEnvironment.dist == Dist.CLIENT)
            EntrisNeoForgeClient.register(modEventBus);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("2");
        registrar.playToClient(Payloads.Config.TYPE, Payloads.Config.CODEC, (payload, context) ->
                EntrisClient.receive(payload));
        registrar.playToClient(Payloads.Allow.TYPE, Payloads.Allow.CODEC, (payload, context) ->
                EntrisClient.receive(payload));
        registrar.playToClient(Payloads.Score.TYPE, Payloads.Score.CODEC, (payload, context) ->
                EntrisClient.receive(payload));
        registrar.playToServer(Payloads.Start.TYPE, Payloads.Start.CODEC, (payload, context) ->
                EntrisServer.start((ServerPlayer) context.player(), payload.levels()));
        registrar.playToServer(Payloads.Finish.TYPE, Payloads.Finish.CODEC, (payload, context) ->
                EntrisServer.finish((ServerPlayer) context.player(), payload.score()));
        registrar.playToServer(Payloads.Enchant.TYPE, Payloads.Enchant.CODEC, (payload, context) ->
                EntrisServer.enchant((ServerPlayer) context.player(), payload.enchantments()));
    }
}

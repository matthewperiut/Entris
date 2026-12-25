package com.matthewperiut.entris.fabric;

import com.matthewperiut.entris.EntrisClient;
import com.matthewperiut.entris.Payloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class EntrisClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Payloads.Config.TYPE, (payload, context) ->
                context.client().execute(() -> EntrisClient.receive(payload)));
        ClientPlayNetworking.registerGlobalReceiver(Payloads.Allow.TYPE, (payload, context) ->
                context.client().execute(() -> EntrisClient.receive(payload)));
        ClientPlayNetworking.registerGlobalReceiver(Payloads.Score.TYPE, (payload, context) ->
                context.client().execute(() -> EntrisClient.receive(payload)));

        EntrisClient.KEYS.forEach(KeyMappingHelper::registerKeyMapping);
    }
}

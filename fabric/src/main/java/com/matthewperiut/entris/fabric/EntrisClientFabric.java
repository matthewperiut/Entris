package com.matthewperiut.entris.fabric;

import com.matthewperiut.entris.EntrisClient;
import com.matthewperiut.entris.Payloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class EntrisClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Payloads.toServer = message -> ClientPlayNetworking.send(message.id(), EntrisFabric.encode(message));

        ClientPlayNetworking.registerGlobalReceiver(Payloads.Config.ID, (client, handler, buf, sender) -> {
            Payloads.Config payload = Payloads.Config.read(buf);
            client.execute(() -> EntrisClient.receive(payload));
        });
        ClientPlayNetworking.registerGlobalReceiver(Payloads.Allow.ID, (client, handler, buf, sender) -> {
            Payloads.Allow payload = Payloads.Allow.read(buf);
            client.execute(() -> EntrisClient.receive(payload));
        });
        ClientPlayNetworking.registerGlobalReceiver(Payloads.Score.ID, (client, handler, buf, sender) -> {
            Payloads.Score payload = Payloads.Score.read(buf);
            client.execute(() -> EntrisClient.receive(payload));
        });

        EntrisClient.KEYS.forEach(KeyBindingHelper::registerKeyBinding);
    }
}

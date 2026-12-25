package com.matthewperiut.entris.neoforge;

import com.matthewperiut.entris.EntrisClient;
import com.matthewperiut.entris.Payloads;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

class EntrisNeoForgeClient {
    static void register(IEventBus modEventBus) {
        modEventBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.registerCategory(EntrisClient.CATEGORY);
            EntrisClient.KEYS.forEach(key -> {
                key.setKeyConflictContext(KeyConflictContext.GUI);
                event.register(key);
            });
        });
        modEventBus.addListener((RegisterClientPayloadHandlersEvent event) -> {
            event.register(Payloads.Config.TYPE, (payload, context) -> EntrisClient.receive(payload));
            event.register(Payloads.Allow.TYPE, (payload, context) -> EntrisClient.receive(payload));
            event.register(Payloads.Score.TYPE, (payload, context) -> EntrisClient.receive(payload));
        });
    }
}

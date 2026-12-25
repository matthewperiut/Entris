package com.matthewperiut.entris.neoforge;

import com.matthewperiut.entris.EntrisClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

class EntrisNeoForgeClient {
    static void register(IEventBus modEventBus) {
        modEventBus.addListener((RegisterKeyMappingsEvent event) -> {
            EntrisClient.KEYS.forEach(key -> {
                key.setKeyConflictContext(KeyConflictContext.GUI);
                event.register(key);
            });
        });
    }
}

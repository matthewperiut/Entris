package com.matthewperiut.entris.neoforge;

import com.matthewperiut.entris.EntrisClient;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.IEventBus;

class EntrisNeoForgeClient {
    static void register(IEventBus modEventBus) {
        modEventBus.addListener((RegisterKeyMappingsEvent event) -> EntrisClient.KEYS.forEach(key -> {
            key.setKeyConflictContext(KeyConflictContext.GUI);
            event.register(key);
        }));
    }
}

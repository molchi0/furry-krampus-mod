package net.furrykrampus.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.furrykrampus.registry.ModEntities;

public class FurryKrampusClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.FURRY_KRAMPUS, KrampusRenderer::new);
    }
}

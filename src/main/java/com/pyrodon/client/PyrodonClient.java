package com.pyrodon.client;

import com.pyrodon.PyrodonMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class PyrodonClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(PyrodonModel.LAYER, PyrodonModel::createBodyLayer);
        EntityRendererRegistry.register(PyrodonMod.PYRODON, PyrodonRenderer::new);
    }
}

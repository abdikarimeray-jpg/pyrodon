package com.pyrodon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pyrodon.PyrodonEntity;
import com.pyrodon.PyrodonMod;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class PyrodonRenderer extends MobRenderer<PyrodonEntity, PyrodonModel> {
    private static final ResourceLocation TEXTURE = PyrodonMod.id("textures/entity/pyrodon.png");

    public PyrodonRenderer(EntityRendererProvider.Context context) {
        super(context, new PyrodonModel(context.bakeLayer(PyrodonModel.LAYER)), 20.0F);
    }

    @Override
    protected void scale(PyrodonEntity entity, PoseStack pose, float partialTick) {
        pose.scale(35.0F, 35.0F, 35.0F);
    }

    @Override
    public boolean shouldRender(PyrodonEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    protected int getBlockLightLevel(PyrodonEntity entity, BlockPos pos) {
        return 15; // светится в темноте
    }

    @Override
    public ResourceLocation getTextureLocation(PyrodonEntity entity) {
        return TEXTURE;
    }
}

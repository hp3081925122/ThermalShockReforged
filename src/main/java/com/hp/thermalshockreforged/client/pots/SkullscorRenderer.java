package com.hp.thermalshockreforged.client.pots;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.pots.SkullscorEntity;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class SkullscorRenderer extends GeoEntityRenderer<SkullscorEntity> {
    public SkullscorRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 0.5F; widthScale = heightScale = 1; }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    @Override public RenderType getRenderType(SkullscorEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<SkullscorEntity> {
        @Override public ResourceLocation getModelResource(SkullscorEntity entity) { return resource("geo/skullscor.geo.json"); }
        @Override public ResourceLocation getAnimationResource(SkullscorEntity entity) { return resource("animations/skullscor.animation.json"); }
        @Override public ResourceLocation getTextureResource(SkullscorEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(SkullscorEntity entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            var head = getAnimationProcessor().getBone("head"); var data = ClipController.extra(state, EntityModelData.class);
            if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
}

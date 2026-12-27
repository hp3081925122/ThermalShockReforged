package com.hp.thermalshockreforged.client.sanctum;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.sanctum.FrostilyteGunnerEntity;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class FrostilyteGunnerRenderer extends GeoEntityRenderer<FrostilyteGunnerEntity> {
    public FrostilyteGunnerRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; widthScale = heightScale = 1.1F; }
    @Override public RenderType getRenderType(FrostilyteGunnerEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Model extends AnimatedGeoModel<FrostilyteGunnerEntity> {
        @Override public ResourceLocation getModelResource(FrostilyteGunnerEntity entity) { return resource("geo/frostilyte_gunner_rubicon.geo.json"); }
        @Override public ResourceLocation getTextureResource(FrostilyteGunnerEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public ResourceLocation getAnimationResource(FrostilyteGunnerEntity entity) { return resource("animations/frostilyte_gunner_rubicon.animation.json"); }
        @Override public void setCustomAnimations(FrostilyteGunnerEntity entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            var head = getAnimationProcessor().getBone("head");
            var data = ClipController.extra(state, EntityModelData.class);
            if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
}

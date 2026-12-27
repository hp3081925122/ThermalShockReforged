package com.hp.thermalshockreforged.client.effigy;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.entity.effigy.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class EffigyRenderer extends GeoEntityRenderer<EffigyEntity> {
    public EffigyRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .5F; }
    public static void register(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(EffigyContent.EFFIGY.get(), EffigyRenderer::new); event.registerEntityRenderer(EffigyContent.STRIKE.get(), NoopRenderer::new); }
    @Override public RenderType getRenderType(EffigyEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<EffigyEntity> {
        @Override public ResourceLocation getModelResource(EffigyEntity entity) { return EffigyContent.id("geo/effigy.geo.json"); }
        @Override public ResourceLocation getAnimationResource(EffigyEntity entity) { return EffigyContent.id("animations/effigy.animation.json"); }
        @Override public ResourceLocation getTextureResource(EffigyEntity entity) { return EffigyContent.id("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(EffigyEntity entity, int instance, AnimationEvent state) {
            super.setCustomAnimations(entity, instance, state);
            var head = getAnimationProcessor().getBone("head"); var data = ClipController.extra(state, EntityModelData.class);
            if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
}

package com.hp.thermalshockreforged.client.maiden;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.entity.maiden.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class MaidenRenderer extends GeoEntityRenderer<MaidenEntity> {
    public MaidenRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = .7F; }
    public static void register(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(MaidenContent.MAIDEN.get(), MaidenRenderer::new); event.registerEntityRenderer(MaidenContent.VOLLEY.get(), NoopRenderer::new); }
    @Override public RenderType getRenderType(MaidenEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    private static final class Model extends AnimatedGeoModel<MaidenEntity> {
        @Override public ResourceLocation getModelResource(MaidenEntity entity) { return MaidenContent.id("geo/maiden.geo.json"); }
        @Override public ResourceLocation getAnimationResource(MaidenEntity entity) { return MaidenContent.id("animations/maiden.animation.json"); }
        @Override public ResourceLocation getTextureResource(MaidenEntity entity) { return MaidenContent.id("textures/entities/" + entity.texture() + ".png"); }
    }
}

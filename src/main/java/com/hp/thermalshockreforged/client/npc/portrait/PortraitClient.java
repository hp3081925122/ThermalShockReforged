package com.hp.thermalshockreforged.client.npc.portrait;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.npc.portrait.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.*;

public final class PortraitClient {
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(PortraitContent.PORTRAIT.get(), Renderer::new); }
    public static void screens(com.hp.thermalshockreforged.client.ClientBindings event) { for (int page = 1; page <= 4; page++) event.register(PortraitContent.menu(page), PortraitScreen::new); }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoEntityRenderer<PortraitCharacterEntity> {
        Renderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 0; widthScale = heightScale = 1; }
        @Override public RenderType getRenderType(PortraitCharacterEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model extends AnimatedGeoModel<PortraitCharacterEntity> {
        @Override public ResourceLocation getModelResource(PortraitCharacterEntity entity) { return id("geo/portrait_entity.geo.json"); }
        @Override public ResourceLocation getAnimationResource(PortraitCharacterEntity entity) { return id("animations/portrait_entity.animation.json"); }
        @Override public ResourceLocation getTextureResource(PortraitCharacterEntity entity) { return id("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(PortraitCharacterEntity entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            var head = getAnimationProcessor().getBone("head"); var data = ClipController.extra(state, EntityModelData.class);
            if (head != null && data != null) { head.setRotationX(data.headPitch * Mth.DEG_TO_RAD); head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
}

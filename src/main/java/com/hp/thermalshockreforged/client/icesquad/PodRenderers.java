package com.hp.thermalshockreforged.client.icesquad;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.icesquad.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

public final class PodRenderers {
    private PodRenderers() { }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(IceSquadContent.DROP_POD.get(), PodRenderer::new);
        event.registerEntityRenderer(IceSquadContent.DEPLOYMENT_TASK.get(), InvisibleRenderer::new);
    }
    public static void particles(RegisterParticleProvidersEvent event) { event.register(IceSquadContent.FOG_CLOUD.get(), FogCloudParticle.Provider::new); }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Model extends AnimatedGeoModel<BlizzardDropPodEntity> {
        @Override public ResourceLocation getModelResource(BlizzardDropPodEntity pod) { return resource("geo/drop_pod.geo.json"); }
        @Override public ResourceLocation getAnimationResource(BlizzardDropPodEntity pod) { return resource("animations/drop_pod.animation.json"); }
        @Override public ResourceLocation getTextureResource(BlizzardDropPodEntity pod) { return resource("textures/entities/" + pod.texture() + ".png"); }
    }
    private static final class PodRenderer extends GeoEntityRenderer<BlizzardDropPodEntity> {
        private PodRenderer(EntityRendererProvider.Context context) { super(context, new Model()); shadowRadius = 0.5F; widthScale = heightScale = 1; }
        @Override public RenderType getRenderType(BlizzardDropPodEntity pod, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class InvisibleRenderer extends EntityRenderer<DeploymentTaskEntity> {
        private InvisibleRenderer(EntityRendererProvider.Context context) { super(context); }
        @Override public void render(DeploymentTaskEntity task, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) { }
        @Override public ResourceLocation getTextureLocation(DeploymentTaskEntity task) { return new ResourceLocation("textures/misc/white.png"); }
    }
}

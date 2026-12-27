package com.hp.thermalshockreforged.client.icesquad;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.icesquad.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;

public final class BastionRenderers {
    private BastionRenderers() { }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(IceSquadContent.GUNNER.get(), context -> new Renderer(context, "icidrobastion", "head", 1, 0.5F, null));
        event.registerEntityRenderer(IceSquadContent.BURNER.get(), context -> new Renderer(context, "icidrobastion", "head", 1, 0.5F, null));
    }
    public static void particles(RegisterParticleProvidersEvent event) {
        event.register(IceSquadContent.LOD_TRAIL.get(), sprites -> new BastionParticles.DriftProvider(sprites, 6, 3, .25F, -.5F, 0, .9F));
        event.register(IceSquadContent.LOD_SHELL.get(), sprites -> new BastionParticles.DriftProvider(sprites, 20, 0, .25F, 0, 1, 1));
        event.register(IceSquadContent.LOD_PUFF.get(), sprites -> new BastionParticles.DriftProvider(sprites, 12, 6, .25F, 1.2F, -.05F, .88F));
        event.register(IceSquadContent.LOD_MARK.get(), sprites -> new BastionParticles.FlatProvider(sprites, 0));
        event.register(IceSquadContent.LOD_BURST.get(), sprites -> new BastionParticles.BurstProvider(sprites, 12));
        event.register(IceSquadContent.POZAR_FLAME.get(), sprites -> new BastionParticles.DriftProvider(sprites, 13, 3, .25F, 1.6F, -.06F, .97F));
        event.register(IceSquadContent.POZAR_EMBER.get(), sprites -> new BastionParticles.DriftProvider(sprites, 14, 8, .125F, 0, .15F, .96F));
        event.register(IceSquadContent.POZAR_MARK.get(), sprites -> new BastionParticles.FlatProvider(sprites, 0));
        event.register(IceSquadContent.POZAR_BURST.get(), sprites -> new BastionParticles.BurstProvider(sprites, 10));
        event.register(IceSquadContent.LOD_CRACK.get(), sprites -> new BastionParticles.FlatProvider(sprites, 0));
        event.register(IceSquadContent.LOD_SPIKE.get(), sprites -> new BastionParticles.PillarProvider(sprites, 14));
        event.register(IceSquadContent.LOD_MINE.get(), sprites -> new BastionParticles.FlatProvider(sprites, 2));
        event.register(IceSquadContent.POZAR_SHELL.get(), sprites -> new BastionParticles.DriftProvider(sprites, 20, 0, .25F, 0, 1, 1));
        event.register(IceSquadContent.POZAR_RING.get(), sprites -> new BastionParticles.FlatProvider(sprites, 0));
        event.register(IceSquadContent.POZAR_PILLAR.get(), sprites -> new BastionParticles.PillarProvider(sprites, 16));
        event.register(IceSquadContent.THERMAL_BURST.get(), sprites -> new BastionParticles.BurstProvider(sprites, 12));
    }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Model extends AnimatedGeoModel<BastionEntity> {
        private final String id;
        private final String bone;
        private Model(String id, String bone) { this.id = id; this.bone = bone; }
        @Override public ResourceLocation getModelResource(BastionEntity entity) { return resource("geo/" + id + ".geo.json"); }
        @Override public ResourceLocation getAnimationResource(BastionEntity entity) { return resource("animations/" + id + ".animation.json"); }
        @Override public ResourceLocation getTextureResource(BastionEntity entity) { return resource("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(BastionEntity entity, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(entity, instanceId, state);
            if (bone == null) return;
            var current = getAnimationProcessor().getBone(bone); var data = ClipController.extra(state, EntityModelData.class);
            if (current != null && data != null) { current.setRotationX(data.headPitch * Mth.DEG_TO_RAD); current.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
    private static final class Renderer extends GeoEntityRenderer<BastionEntity> {
        private Renderer(EntityRendererProvider.Context context, String id, String bone, float scale, float shadow, String glow) {
            super(context, new Model(id, bone)); widthScale = heightScale = scale; shadowRadius = shadow; if (glow != null) addLayer(new Glow(this, glow));
        }
        @Override public RenderType getRenderType(BastionEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Glow extends GeoLayerRenderer<BastionEntity> {
        private final ResourceLocation texture;
        private Glow(software.bernie.geckolib3.renderers.geo.IGeoRenderer<BastionEntity> renderer, String texture) { super(renderer); this.texture = resource("textures/entities/" + texture + ".png"); }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, BastionEntity entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            var glow = RenderType.eyes(texture);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}

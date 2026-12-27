package com.hp.thermalshockreforged.client.sopel;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.client.particle.AaaStationaryParticle;
import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import com.hp.thermalshockreforged.entity.sopel.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.extensions.common.*;
import static com.hp.thermalshockreforged.entity.sopel.SopelEntityContent.*;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class HighDirectorSopelRenderer<T extends AnimatedMonsterEntity> extends GeoEntityRenderer<T> {
    private HighDirectorSopelRenderer(EntityRendererProvider.Context context, boolean drone) {
        super(context, new Model<>(drone ? "servitor" : "sopel"));
        shadowRadius = drone ? 1 : .5F;
        addLayer(new Glow<>(this, drone ? "servitor_black_glow" : "sopelglow"));
    }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SOPEL.get(), context -> new HighDirectorSopelRenderer<>(context, false));
        event.registerEntityRenderer(DORMANT.get(), context -> new HighDirectorSopelRenderer<>(context, false));
        event.registerEntityRenderer(DOWNED.get(), context -> new HighDirectorSopelRenderer<>(context, false));
        event.registerEntityRenderer(SERVITOR.get(), context -> new HighDirectorSopelRenderer<>(context, true));
        event.registerEntityRenderer(SUMMONED.get(), context -> new HighDirectorSopelRenderer<>(context, true));
        event.registerEntityRenderer(BLUE.get(), NoopRenderer::new);
        event.registerEntityRenderer(RED.get(), NoopRenderer::new);
        event.registerEntityRenderer(BIG.get(), NoopRenderer::new);
        TracerRenderers.register(event);
    }
    @SubscribeEvent public static void particles(RegisterParticleProvidersEvent event) {
        var lit = ParticleRenderType.PARTICLE_SHEET_LIT;
        event.register(FLAME.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "sopelfire", 0, lit, true, true, 0));
        event.register(WARNING.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "vulner", 0, lit, true, true, 0));
        event.register(BLUE_STRIKE.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "lowdownstrike", 0, lit, true, true, 0));
        event.register(RED_STRIKE.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "reddownstrike", 0, lit, true, true, 0));
        event.register(BIG_STRIKE.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "bigdownstrike", 0, lit, true, true, 0));
        event.register(BALL_BUST.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "ballbust", 1, lit, true, false, 0));
        event.register(FROST_SPIN.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "frostspin", 1, lit, true, false, 0));
        event.register(RED_SPIN.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "redspin", 1, lit, true, false, 0));
        event.register(SERVITOR_SPAWN.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "servitorspawn", 0, lit, true, false, 0));
        event.register(SERVITOR_DEATH.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "servitordeath", 0, lit, true, false, 0));
        event.register(SERVITOR_DESPAWN.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "servitordespawn", 0, lit, true, false, 0));
    }
    @SubscribeEvent
    public static void extensionsSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent setup) {
        setup.enqueueWork(() -> extensions(new com.hp.thermalshockreforged.client.ClientBindings()));
    }

    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override public boolean isVisibleInInventory(MobEffectInstance instance) { return false; }
            @Override public boolean isVisibleInGui(MobEffectInstance instance) { return false; }
        }, VULNER.get());
    }
    @Override public RenderType getRenderType(T entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    @Override protected float getDeathMaxRotation(T entity) { return 0; }

    private static final class Model<T extends AnimatedMonsterEntity> extends AnimatedGeoModel<T> {
        private final String model;
        Model(String model) { this.model = model; }
        @Override public ResourceLocation getModelResource(T entity) { return id("geo/" + model + ".geo.json"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return id("animations/" + model + ".animation.json"); }
        @Override public ResourceLocation getTextureResource(T entity) { return id("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(T entity, int instance, AnimationEvent state) {
            super.setCustomAnimations(entity, instance, state);
            if (entity instanceof HighDirectorSopelEntity boss && !boss.active()) return;
            var head = getAnimationProcessor().getBone("head");
            var data = ClipController.extra(state, EntityModelData.class);
            if (head != null && data != null) {
                head.setRotationX(data.headPitch * Mth.DEG_TO_RAD);
                head.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD);
            }
        }
    }
    private static final class Glow<T extends AnimatedMonsterEntity> extends GeoLayerRenderer<T> {
        private final ResourceLocation texture;
        Glow(HighDirectorSopelRenderer<T> renderer, String name) {
            super(renderer);
            texture = id("textures/entities/" + name + ".png");
        }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float swing, float amount, float partialTick, float age, float yaw, float pitch) {
            var model = getEntityModel().getModel(getEntityModel().getModelResource(entity));
            var glow = RenderType.eyes(texture);
            getRenderer().render(model, entity, partialTick, glow, pose, buffers, buffers.getBuffer(glow), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}

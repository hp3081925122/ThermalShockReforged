package com.hp.thermalshockreforged.client.sopel;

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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.*;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import static com.hp.thermalshockreforged.entity.sopel.SopelEntityContent.*;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT)
public final class HighDirectorSopelRenderer<T extends AnimatedMonsterEntity> extends GeoEntityRenderer<T> {
    private HighDirectorSopelRenderer(EntityRendererProvider.Context context, boolean drone) {
        super(context, new Model<>(drone ? "servitor" : "sopel"));
        shadowRadius = drone ? 1 : .5F;
        addRenderLayer(new Glow<>(this, drone ? "servitor_black_glow" : "sopelglow"));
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
        event.registerSpriteSet(FLAME.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "sopelfire", 0, lit, true, true, 0));
        event.registerSpriteSet(WARNING.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "vulner", 0, lit, true, true, 0));
        event.registerSpriteSet(BLUE_STRIKE.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "lowdownstrike", 0, lit, true, true, 0));
        event.registerSpriteSet(RED_STRIKE.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "reddownstrike", 0, lit, true, true, 0));
        event.registerSpriteSet(BIG_STRIKE.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "bigdownstrike", 0, lit, true, true, 0));
        event.registerSpriteSet(BALL_BUST.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "ballbust", 1, lit, true, false, 0));
        event.registerSpriteSet(FROST_SPIN.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "frostspin", 1, lit, true, false, 0));
        event.registerSpriteSet(RED_SPIN.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "redspin", 1, lit, true, false, 0));
        event.registerSpriteSet(SERVITOR_SPAWN.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "servitorspawn", 0, lit, true, false, 0));
        event.registerSpriteSet(SERVITOR_DEATH.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "servitordeath", 0, lit, true, false, 0));
        event.registerSpriteSet(SERVITOR_DESPAWN.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "servitordespawn", 0, lit, true, false, 0));
    }
    @SubscribeEvent public static void extensions(RegisterClientExtensionsEvent event) {
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override public boolean isVisibleInInventory(MobEffectInstance instance) { return false; }
            @Override public boolean isVisibleInGui(MobEffectInstance instance) { return false; }
        }, VULNER);
    }
    @Override public RenderType getRenderType(T entity, ResourceLocation texture, MultiBufferSource buffers, float partialTick) { return RenderType.entityTranslucent(texture); }
    @Override protected float getDeathMaxRotation(T entity) { return 0; }

    private static final class Model<T extends AnimatedMonsterEntity> extends GeoModel<T> {
        private final String model;
        Model(String model) { this.model = model; }
        @Override public ResourceLocation getModelResource(T entity) { return id("geo/" + model + ".geo.json"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return id("animations/" + model + ".animation.json"); }
        @Override public ResourceLocation getTextureResource(T entity) { return id("textures/entities/" + entity.texture() + ".png"); }
        @Override public void setCustomAnimations(T entity, long instance, AnimationState<T> state) {
            super.setCustomAnimations(entity, instance, state);
            if (entity instanceof HighDirectorSopelEntity boss && !boss.active()) return;
            var head = getAnimationProcessor().getBone("head");
            var data = state.getData(DataTickets.ENTITY_MODEL_DATA);
            if (head != null && data != null) {
                head.setRotX(data.headPitch() * Mth.DEG_TO_RAD);
                head.setRotY(data.netHeadYaw() * Mth.DEG_TO_RAD);
            }
        }
    }
    private static final class Glow<T extends AnimatedMonsterEntity> extends GeoRenderLayer<T> {
        private final ResourceLocation texture;
        Glow(HighDirectorSopelRenderer<T> renderer, String name) {
            super(renderer);
            texture = id("textures/entities/" + name + ".png");
        }
        @Override public void render(PoseStack pose, T entity, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer vertices, float partialTick, int light, int overlay) {
            var glow = RenderType.eyes(texture);
            getRenderer().reRender(model, pose, buffers, entity, glow, buffers.getBuffer(glow), partialTick, light, OverlayTexture.NO_OVERLAY, -1);
        }
    }
}

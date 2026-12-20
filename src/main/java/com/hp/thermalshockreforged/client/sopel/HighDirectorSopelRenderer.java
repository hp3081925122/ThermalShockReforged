package com.hp.thermalshockreforged.client.sopel;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.client.particle.AaaStationaryParticle;
import com.hp.thermalshockreforged.entity.base.AnimatedMonsterEntity;
import com.hp.thermalshockreforged.entity.sopel.*;
import com.hp.thermalshockreforged.client.geo.*;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import com.geckolib.renderer.base.BoneSnapshots;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.*;
import static com.hp.thermalshockreforged.entity.sopel.SopelEntityContent.*;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT)
public final class HighDirectorSopelRenderer<T extends AnimatedMonsterEntity> extends TsrGeoEntityRenderer<T> {
    private HighDirectorSopelRenderer(EntityRendererProvider.Context context, boolean drone) {
        super(context, new Model<>(drone ? "servitor" : "sopel"));
        shadowRadius = drone ? 1 : .5F;
        withRenderLayer(new GeoEyesLayer<>(this, id("textures/entities/" + (drone ? "servitor_black_glow" : "sopelglow") + ".png")));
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
        var lit = SingleQuadParticle.Layer.OPAQUE;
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
    @Override protected RenderType visibleRenderType(EntityRenderState state, Identifier texture) { return RenderTypes.entityTranslucent(texture); }
    @Override protected float getDeathMaxRotation(GeoRenderState state) { return 0; }

    private static final class Model<T extends AnimatedMonsterEntity> extends TsrGeoModel<T> {
        private final String model;
        Model(String model) { this.model = model; }
        @Override public Identifier getModelResource(T entity) { return id(model); }
        @Override public Identifier getAnimationResource(T entity) { return id(model); }
        @Override public Identifier getTextureResource(T entity) { return id("textures/entities/" + entity.texture() + ".png"); }
        @Override public void adjustBones(GeoRenderState state, BoneSnapshots bones) {
            if (state instanceof EntityRenderState entity && (entity.entityType == DORMANT.get() || entity.entityType == DOWNED.get())) return;
            lookAt(state, bones, "head");
        }
    }
}

package com.hp.thermalshockreforged.client.hunters;

import com.hp.thermalshockreforged.animation.GeoEntity;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.hunters.*;
import java.util.function.Function;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class HuntersRenderers {
    private HuntersRenderers() { }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HuntersContent.FROSTILYTE.get(), context -> new Renderer<>(context, new Model<>("frostilyte_rubicon", FrostilyteEntity::texture, true)));
        event.registerEntityRenderer(HuntersContent.RAZORWING.get(), context -> new Renderer<>(context, new Model<>("razorwing", RazorwingEntity::texture, false)));
        event.registerEntityRenderer(HuntersContent.RUBY_ARMOURED_RAZORWING.get(), context -> new Renderer<>(context, new Model<>("razorwing", RazorwingEntity::texture, false)));
        event.registerEntityRenderer(HuntersContent.BLOOD_ARMOURED_RAZORWING.get(), context -> new Renderer<>(context, new Model<>("razorwing", RazorwingEntity::texture, false)));
    }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Model<T extends Mob & GeoEntity> extends AnimatedGeoModel<T> {
        private final String model;
        private final Function<T, String> texture;
        private final boolean head;
        private Model(String model, Function<T, String> texture, boolean head) { this.model = model; this.texture = texture; this.head = head; }
        @Override public ResourceLocation getModelResource(T entity) { return resource("geo/" + model + ".geo.json"); }
        @Override public ResourceLocation getTextureResource(T entity) { return resource("textures/entities/" + texture.apply(entity) + ".png"); }
        @Override public ResourceLocation getAnimationResource(T entity) { return resource("animations/" + model + ".animation.json"); }
        @Override
        public void setCustomAnimations(T entity, int id, AnimationEvent state) {
            super.setCustomAnimations(entity, id, state);
            if (!head) return;
            var bone = getAnimationProcessor().getBone("head");
            var data = ClipController.extra(state, EntityModelData.class);
            if (bone != null && data != null) { bone.setRotationX(data.headPitch * Mth.DEG_TO_RAD); bone.setRotationY(data.netHeadYaw * Mth.DEG_TO_RAD); }
        }
    }
    private static final class Renderer<T extends Mob & GeoEntity> extends GeoEntityRenderer<T> {
        private Renderer(EntityRendererProvider.Context context, AnimatedGeoModel<T> model) { super(context, model); shadowRadius = 0.5F; widthScale = heightScale = 1; }
        @Override public RenderType getRenderType(T entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
}

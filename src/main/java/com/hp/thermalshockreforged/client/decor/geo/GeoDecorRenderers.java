package com.hp.thermalshockreforged.client.decor.geo;

import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;
import software.bernie.geckolib3.renderers.geo.GeoBlockRenderer;

import com.hp.thermalshockreforged.content.decor.geo.*;
import com.hp.thermalshockreforged.client.particle.AaaStationaryParticle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.extensions.common.*;

public final class GeoDecorRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        for (GeoDecorKind kind : GeoDecorKind.values()) event.registerBlockEntityRenderer(GeoDecorContent.entity(kind), BlockRenderer::new);
        event.registerEntityRenderer(BrimstoneCakeConsumption.TYPE.get(), NoopRenderer::new);
    }

    public static void particles(RegisterParticleProvidersEvent event) {
        for (int index = 0; index < GeoDecorContent.HOLOGRAM_PARTICLES.size(); index++) {
            String effect = "holo" + (index + 1);
            event.register(GeoDecorContent.HOLOGRAM_PARTICLES.get(index).get(), sprites -> new AaaStationaryParticle.Provider(sprites, effect, 0, ParticleRenderType.PARTICLE_SHEET_LIT, true, false, 0));
        }
    }

    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.registerBlock(new IClientBlockExtensions() {
            @Override public boolean addHitEffects(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.world.phys.HitResult target, net.minecraft.client.particle.ParticleEngine manager) {
                if (target instanceof net.minecraft.world.phys.BlockHitResult hit) {
                    var main = DecorPartBlock.main(level, hit.getBlockPos(), state);
                    if (main != null) manager.crack(main, hit.getDirection());
                }
                return true;
            }
            @Override public boolean addDestroyEffects(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.client.particle.ParticleEngine manager) { return true; }
        }, GeoDecorContent.DECOR_PART.get());
        for (GeoDecorKind kind : GeoDecorKind.values()) event.registerItem(new IClientItemExtensions() {
            private ItemRenderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new ItemRenderer();
                return renderer;
            }
        }, GeoDecorContent.item(kind));
    }

    private static final class BlockRenderer extends GeoBlockRenderer<GeoDecorBlockEntity> {
        private static final float[] BEAM_COLOR = { 95 / 255F, 212 / 255F, 1F };
        private static final int BEAM_RANGE = 256;
        private BlockRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context context) { super(context, new Model<>()); }
        private static boolean beacon(net.minecraft.world.level.block.entity.BlockEntity candidate) { return candidate instanceof GeoDecorBlockEntity entity && entity.kind == GeoDecorKind.FRIGID_ALTAR; }
        @Override public void render(net.minecraft.world.level.block.entity.BlockEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
            super.render(entity, partialTick, poseStack, buffers, packedLight, packedOverlay);
            if (!beacon(entity) || entity.getLevel() == null) return;
            int height = net.minecraft.client.renderer.blockentity.BeaconRenderer.MAX_RENDER_Y - entity.getBlockPos().getY();
            if (height <= 1) return;
            net.minecraft.client.renderer.blockentity.BeaconRenderer.renderBeaconBeam(poseStack, buffers, net.minecraft.client.renderer.blockentity.BeaconRenderer.BEAM_LOCATION, partialTick, 1, entity.getLevel().getGameTime(), 1, height, BEAM_COLOR, .2F, .25F);
        }
        @Override public boolean shouldRenderOffScreen(net.minecraft.world.level.block.entity.BlockEntity entity) { return beacon(entity) || super.shouldRenderOffScreen(entity); }
        @Override public boolean shouldRender(net.minecraft.world.level.block.entity.BlockEntity entity, net.minecraft.world.phys.Vec3 camera) {
            if (!beacon(entity)) return super.shouldRender(entity, camera);
            return net.minecraft.world.phys.Vec3.atCenterOf(entity.getBlockPos()).multiply(1, 0, 1).closerThan(camera.multiply(1, 0, 1), BEAM_RANGE);
        }
        @Override public RenderType getRenderType(GeoDecorBlockEntity entity, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class ItemRenderer extends GeoItemRenderer<GeoDecorItem> {
        private ItemRenderer() { super(new Model<>()); }
        @Override public RenderType getRenderType(GeoDecorItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class Model<T extends IAnimatable> extends AnimatedGeoModel<T> {
        private GeoDecorKind kind(T entity) { return entity instanceof GeoDecorBlockEntity block ? block.kind : ((GeoDecorItem)entity).kind; }
        private String civilianAsset(T entity) {
            int variant = entity instanceof GeoDecorBlockEntity block ? block.getBlockState().getValue(DialogueBlock.VARIANT) : 0;
            return variant == 8 ? "weird_plant" : variant == 6 ? "neon_lime_sootling" : "civil" + (variant + 1);
        }
        @Override public ResourceLocation getModelResource(T entity) { return new ResourceLocation("thermal_shock_reforged", kind(entity) == GeoDecorKind.CIVILIAN ? "geo/" + civilianAsset(entity) + ".geo.json" : kind(entity).model); }
        @Override public ResourceLocation getTextureResource(T entity) {
            String texture = kind(entity).texture;
            if (entity instanceof GeoDecorBlockEntity block && block.kind == GeoDecorKind.CAPSULE) texture = "textures/block/" + switch (block.getBlockState().getValue(CapsuleBlock.VARIANT)) {
                case 1 -> "capsule_errant";
                case 2 -> "capsule_frostilyte";
                case 3 -> "capsule_kilolyte";
                case 4 -> "capsule_ripple";
                default -> "capsule";
            } + ".png";
            if (entity instanceof GeoDecorBlockEntity block && block.kind == GeoDecorKind.SHALE_POT) texture = "textures/block/pot" + (block.getBlockState().getValue(ShalePotBlock.VARIANT) + 1) + ".png";
            if (kind(entity) == GeoDecorKind.CIVILIAN) texture = "textures/block/" + (civilianAsset(entity).equals("neon_lime_sootling") ? "neon_sootling" : civilianAsset(entity)) + ".png";
            return new ResourceLocation("thermal_shock_reforged", texture);
        }
        @Override public ResourceLocation getAnimationResource(T entity) { return new ResourceLocation("thermal_shock_reforged", kind(entity) == GeoDecorKind.CIVILIAN ? "animations/" + civilianAsset(entity) + ".animation.json" : kind(entity).animation); }
    }
}

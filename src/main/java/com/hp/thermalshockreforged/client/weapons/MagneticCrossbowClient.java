package com.hp.thermalshockreforged.client.weapons;

import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.weapons.MagneticCrossbowItem;
import com.hp.thermalshockreforged.content.weapons.WeaponContent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

final class MagneticCrossbowClient {
    private MagneticCrossbowClient() { }
    static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.registerItem(new IClientItemExtensions() {
            private Renderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { if (renderer == null) renderer = new Renderer(); return renderer; }
            @Override public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return !stack.isEmpty() && entity.getUsedItemHand() == hand ? ZapGauntletArmPose.POSE : HumanoidModel.ArmPose.EMPTY;
            }
            @Override public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
                pose.translate((arm == HumanoidArm.RIGHT ? 1 : -1) * .56F, -.52F, -.72F);
                if (player.getUseItem() == stack) pose.translate(.05, .05, .05);
                return true;
            }
        }, WeaponContent.MAGNETIC_CROSSBOW.get(), WeaponContent.ZENITH_CROSSBOW.get());
    }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoItemRenderer<MagneticCrossbowItem> {
        private static TransformType perspective;
        @Override public void renderByItem(ItemStack stack, TransformType type, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            TransformType previous = perspective;
            perspective = type;
            try { super.renderByItem(stack, type, pose, buffers, light, overlay); }
            finally { perspective = previous; }
        }
        private Renderer() { super(new Model()); }
        @Override public RenderType getRenderType(MagneticCrossbowItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model extends AnimatedGeoModel<MagneticCrossbowItem> {
        @Override public void setCustomAnimations(MagneticCrossbowItem item, int instanceId, AnimationEvent state) {
            super.setCustomAnimations(item, instanceId, state);
            if (!item.isZenith()) return;
            var perspective = Renderer.perspective;
            if (perspective != TransformType.FIRST_PERSON_RIGHT_HAND && perspective != TransformType.FIRST_PERSON_LEFT_HAND) return;
            var left = getAnimationProcessor().getBone("leftbowarm");
            var right = getAnimationProcessor().getBone("rightbowarm");
            if (left != null) { left.setScaleX(.75F); left.setScaleY(.75F); left.setScaleZ(.75F); }
            if (right != null) { right.setScaleX(.75F); right.setScaleY(.75F); right.setScaleZ(.75F); }
        }
        @Override public ResourceLocation getModelResource(MagneticCrossbowItem item) { return resource("geo/magnetic_crossbow.geo.json"); }
        @Override public ResourceLocation getTextureResource(MagneticCrossbowItem item) { return resource("textures/item/" + item.textureName() + ".png"); }
        @Override public ResourceLocation getAnimationResource(MagneticCrossbowItem item) { return resource("animations/magnetic_crossbow.animation.json"); }
    }
}

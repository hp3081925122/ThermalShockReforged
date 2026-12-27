package com.hp.thermalshockreforged.client.weapons;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.weapons.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.*;

final class ZapGauntletClient {
    private ZapGauntletClient() { }
    static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.registerItem(new IClientItemExtensions() {
            private Renderer renderer;
            @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new Renderer();
                return renderer;
            }
            @Override public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return !stack.isEmpty() && entity.getUsedItemHand() == hand ? ZapGauntletArmPose.POSE : HumanoidModel.ArmPose.EMPTY;
            }
            @Override public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
                pose.translate((arm == HumanoidArm.RIGHT ? 1 : -1) * .56F, -.52F, -.72F);
                if (player.getUseItem() == stack) pose.translate(.05, .05, .05);
                return true;
            }
        }, WeaponContent.ZAP_GAUNTLET.get());
    }
    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoItemRenderer<ZapGauntletItem> {
        private Renderer() { super(new Model()); }
        @Override public RenderType getRenderType(ZapGauntletItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model extends AnimatedGeoModel<ZapGauntletItem> {
        @Override public ResourceLocation getModelResource(ZapGauntletItem item) { return resource("geo/zap_gauntlet.geo.json"); }
        @Override public ResourceLocation getTextureResource(ZapGauntletItem item) { return resource("textures/item/zap_gauntlet_1.png"); }
        @Override public ResourceLocation getAnimationResource(ZapGauntletItem item) { return resource("animations/zap_gauntlet.animation.json"); }
    }
}

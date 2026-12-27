package com.hp.thermalshockreforged.client.bio;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;
import net.minecraftforge.event.TickEvent.ClientTickEvent;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.bio.*;
import com.hp.thermalshockreforged.client.weapons.ZapGauntletArmPose;
import net.minecraftforge.client.event.*;
import net.minecraftforge.common.MinecraftForge;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.*;

final class SurstrommingClient {
    private SurstrommingClient() { }
    static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        MinecraftForge.EVENT_BUS.addListener(SurstrommingClient::tick);
        MinecraftForge.EVENT_BUS.addListener(SurstrommingClient::logout);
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
        }, BioContent.SURSTROMMING.get());
    }
    private static void tick(ClientTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return; BioContent.SURSTROMMING.get().pruneAnimations(); }
    private static void logout(ClientPlayerNetworkEvent.LoggingOut event) { BioContent.SURSTROMMING.get().clearAnimations(); }

    private static ResourceLocation resource(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    private static final class Renderer extends GeoItemRenderer<SurstrommingItem> {
        private Renderer() { super(new Model()); }
        @Override public RenderType getRenderType(SurstrommingItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }
    private static final class Model extends AnimatedGeoModel<SurstrommingItem> {
        @Override public ResourceLocation getModelResource(SurstrommingItem item) { return resource("geo/surstromming.geo.json"); }
        @Override public ResourceLocation getTextureResource(SurstrommingItem item) { return resource("textures/item/surstromming.png"); }
        @Override public ResourceLocation getAnimationResource(SurstrommingItem item) { return resource("animations/surstromming.animation.json"); }
    }
}

package com.hp.thermalshockreforged.client.bio;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.bio.*;
import com.hp.thermalshockreforged.client.weapons.ZapGauntletArmPose;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.common.NeoForge;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.*;
import com.hp.thermalshockreforged.client.geo.*;
import com.hp.thermalshockreforged.compat.GeoRenderProviders;

final class SurstrommingClient {
    private SurstrommingClient() { }
    static void extensions(RegisterClientExtensionsEvent event) {
        NeoForge.EVENT_BUS.addListener(SurstrommingClient::tick);
        NeoForge.EVENT_BUS.addListener(SurstrommingClient::logout);
        GeoRenderProviders.register(TsrRenderProvider.item(() -> new TsrGeoItemRenderer<SurstrommingItem>(new Model())), BioContent.SURSTROMMING.get());
        event.registerItem(new IClientItemExtensions() {
            @Override public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return !stack.isEmpty() && entity.getUsedItemHand() == hand ? ZapGauntletArmPose.POSE.getValue() : HumanoidModel.ArmPose.EMPTY;
            }
            @Override public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
                pose.translate((arm == HumanoidArm.RIGHT ? 1 : -1) * .56F, -.52F, -.72F);
                if (player.getUseItem() == stack) pose.translate(.05, .05, .05);
                return true;
            }
        }, BioContent.SURSTROMMING.get());
    }
    private static void tick(ClientTickEvent.Post event) { BioContent.SURSTROMMING.get().pruneAnimations(); }
    private static void logout(ClientPlayerNetworkEvent.LoggingOut event) { BioContent.SURSTROMMING.get().clearAnimations(); }

    private static Identifier resource(String path) { return Identifier.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, path); }
    private static final class Model extends TsrGeoModel<SurstrommingItem> {
        @Override public Identifier getModelResource(SurstrommingItem item) { return resource("surstromming"); }
        @Override public Identifier getTextureResource(SurstrommingItem item) { return resource("textures/item/surstromming.png"); }
        @Override public Identifier getAnimationResource(SurstrommingItem item) { return resource("surstromming"); }
    }
}

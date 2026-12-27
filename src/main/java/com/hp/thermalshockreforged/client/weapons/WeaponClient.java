package com.hp.thermalshockreforged.client.weapons;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;

import com.hp.thermalshockreforged.content.weapons.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.client.extensions.common.*;
import net.minecraftforge.common.MinecraftForge;

public final class WeaponClient {
    private WeaponClient() { }

    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        ZapGauntletClient.extensions(event);
        FirearmClient.extensions(event);
        MagneticCrossbowClient.extensions(event);
        SpearClient.extensions(event);
        GauntletVolcanoClient.extensions(event);
        ThermoblasterClient.extensions(event);
        BuzzsawClient.extensions(event);
        LiteprismLaserClient.extensions(event);
        ThistleBowClient.extensions(event);
        CoreEjectFlareGunClient.extensions(event);
        CarborGlClient.extensions(event);
        event.registerItem(new IClientItemExtensions() {
            private Renderer renderer;
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new Renderer();
                return renderer;
            }
            @Override
            public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm,
                    ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
                pose.translate((arm == HumanoidArm.RIGHT ? 1 : -1) * 0.56F, -0.52F, -0.72F);
                if (player.getUseItem() == stack) pose.translate(0.05, 0.05, 0.05);
                return true;
            }
        }, WeaponContent.BLINDING_LANTERN.get());
        MinecraftForge.EVENT_BUS.addListener(WeaponClient::tick);
        MinecraftForge.EVENT_BUS.addListener(WeaponClient::logout);
    }

    private static void tick(ClientTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return; WeaponContent.pruneAnimations(); }
    private static void logout(ClientPlayerNetworkEvent.LoggingOut event) { WeaponContent.clearAnimations(); }

    private static final class Renderer extends GeoItemRenderer<BlindingLanternItem> {
        private Renderer() { super(new Model()); }
        @Override
        public RenderType getRenderType(BlindingLanternItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class Model extends AnimatedGeoModel<BlindingLanternItem> {
        private static final ResourceLocation MODEL = new ResourceLocation("thermal_shock_reforged", "geo/blinding_lantern.geo.json");
        private static final ResourceLocation TEXTURE = new ResourceLocation("thermal_shock_reforged", "textures/item/blindinglantern.png");
        private static final ResourceLocation ANIMATION = new ResourceLocation("thermal_shock_reforged", "animations/blinding_lantern.animation.json");
        @Override public ResourceLocation getModelResource(BlindingLanternItem item) { return MODEL; }
        @Override public ResourceLocation getTextureResource(BlindingLanternItem item) { return TEXTURE; }
        @Override public ResourceLocation getAnimationResource(BlindingLanternItem item) { return ANIMATION; }
    }
}

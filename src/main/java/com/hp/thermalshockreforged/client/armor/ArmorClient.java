package com.hp.thermalshockreforged.client.armor;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoArmorRenderer;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.armor.ArmorContent;
import com.hp.thermalshockreforged.content.armor.GeoSetArmorItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

public final class ArmorClient {
    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        for (var entry : ArmorContent.ALL) event.registerItem(new Extension(), entry.get());
        MinecraftForge.EVENT_BUS.addListener(ArmorClient::logout);
    }

    public static void playerTick(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        if (!event.player.getLevel().isClientSide) return;
        if (event.player == Minecraft.getInstance().player) {
            for (var entry : ArmorContent.ALL) entry.get().pruneInstances(event.player.getLevel());
        }
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = event.player.getItemBySlot(slot);
            if (!(stack.getItem() instanceof GeoSetArmorItem item)) continue;
            String animation = (stack.hasTag() ? stack.getTag().getString("geckoAnim") : "");
            item.observeAnimation(event.player, stack, slot, animation);
        }
    }

    private static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        for (var entry : ArmorContent.ALL) entry.get().clearInstances();
    }

    private static final class Extension implements IClientItemExtensions {
        private GeoArmorRenderer<GeoSetArmorItem> renderer;

        @Override
        public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            if (renderer == null) renderer = new Renderer();
            renderer.setCurrentItem(entity, stack, slot).applyEntityStats(original).applySlot(slot);
            return renderer;
        }
    }

    private static final class Renderer extends GeoArmorRenderer<GeoSetArmorItem> {
        private Renderer() { super(new Model()); }

        @Override
        public int getInstanceId(GeoSetArmorItem item) {
            return (int) item.renderInstance((LivingEntity) entityLiving, itemStack, armorSlot);
        }

        @Override
        public RenderType getRenderType(GeoSetArmorItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) {
            return RenderType.entityTranslucent(texture);
        }
    }

    private static final class Model extends AnimatedGeoModel<GeoSetArmorItem> {
        private ResourceLocation resource(GeoSetArmorItem item, String prefix, String suffix) {
            return new ResourceLocation(ThermalShockReforged.MOD_ID, prefix + item.modelName() + suffix);
        }

        @Override public ResourceLocation getModelResource(GeoSetArmorItem item) { return resource(item, "geo/", ".geo.json"); }
        @Override public ResourceLocation getTextureResource(GeoSetArmorItem item) { return new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/item/" + item.textureName() + ".png"); }
        @Override public ResourceLocation getAnimationResource(GeoSetArmorItem item) { return resource(item, "animations/", ".animation.json"); }
    }
}

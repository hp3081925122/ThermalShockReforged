package com.hp.thermalshockreforged.client.remainingcombat;
import com.hp.thermalshockreforged.client.geo.*;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.BoneSnapshots;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import com.hp.thermalshockreforged.compat.GeoRenderProviders;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.client.particle.AaaStationaryParticle;
import com.hp.thermalshockreforged.client.weapons.ZapGauntletArmPose;
import com.hp.thermalshockreforged.content.remainingcombat.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.*;
import net.neoforged.neoforge.common.NeoForge;
import com.geckolib.renderer.*;

public final class RemainingCombatClient {
    private RemainingCombatClient() { }
    public static void extensions(RegisterClientExtensionsEvent event) {
        var items = new net.minecraft.world.item.Item[]{RemainingCombatContent.JELLY_UMBRELLA.get(), RemainingCombatContent.LEGENDARY_JELLY_UMBRELLA.get(), RemainingCombatContent.NET_LAUNCHER.get(), RemainingCombatContent.THE_JUDGE.get(), RemainingCombatContent.PISTON_GAUNTLET.get(),
                RemainingCombatContent.CORRIAL_PISTON.get(), RemainingCombatContent.BLOODYSUCKLE.get()};
        GeoRenderProviders.register(TsrRenderProvider.item(() -> new TsrGeoItemRenderer<AnimatedCombatItem>(new ItemModel())), items);
        GeoRenderProviders.register(TsrRenderProvider.armor(ArmorRenderer::new), RemainingCombatContent.ANTENNAE.get());
        event.registerItem(new IClientItemExtensions() {
            @Override public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return (stack.getItem() instanceof RemainingGunItem || stack.getItem() instanceof BloodysuckleItem) && entity.getUsedItemHand() == hand ? ZapGauntletArmPose.POSE.getValue() : HumanoidModel.ArmPose.EMPTY;
            }
            @Override public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
                pose.translate((arm == HumanoidArm.RIGHT ? 1 : -1) * .56F, -.52F, -.72F);
                if (player.getUseItem() == stack) pose.translate(.05, .05, .05);
                return true;
            }
        }, items);
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override public boolean isVisibleInInventory(MobEffectInstance effect) { return false; }
            @Override public boolean isVisibleInGui(MobEffectInstance effect) { return false; }
        }, RemainingCombatContent.CRYO_VISUAL);
        NeoForge.EVENT_BUS.addListener(RemainingCombatClient::tick);
        NeoForge.EVENT_BUS.addListener(RemainingCombatClient::logout);
    }
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(RemainingCombatContent.TASK.get(), NoopRenderer::new);
        event.registerEntityRenderer(com.hp.thermalshockreforged.content.hyper.HyperContent.BLOODYSUCKLE_BEAM.get(),
                com.hp.thermalshockreforged.client.projectile.SmallBeamRenderer::new);
    }
    public static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(RemainingCombatContent.ICE_BOMB_EFFECT.get(), sprites -> new AaaStationaryParticle.Provider(sprites, "icebomb", 0, net.minecraft.client.particle.SingleQuadParticle.Layer.OPAQUE, false, true, 0));
    }
    private static void tick(ClientTickEvent.Post event) { RemainingCombatContent.pruneAnimations(); }
    private static void logout(ClientPlayerNetworkEvent.LoggingOut event) { RemainingCombatContent.clearAnimations(); }
    private static Identifier resource(String path) { return Identifier.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, path); }
    private static final class ItemModel extends TsrGeoModel<AnimatedCombatItem> {
        @Override public Identifier getModelResource(AnimatedCombatItem item) { return resource(item.modelName()); }
        @Override public Identifier getTextureResource(AnimatedCombatItem item) { return resource("textures/item/" + item.textureName() + ".png"); }
        @Override public Identifier getAnimationResource(AnimatedCombatItem item) { return resource(item.modelName()); }
    }
    private static final class ArmorRenderer extends TsrGeoArmorRenderer<ChorusianAntennaeItem> {
        private ArmorRenderer() { super(new ArmorModel()); }
        @Override public long getInstanceId(ChorusianAntennaeItem item, RenderData data) {
            return ((long) data.entity().getId() << 32) | ((long) data.slot().ordinal() << 28) | (com.geckolib.animatable.GeoItem.getId(data.itemStack()) & 0x0fffffffL);
        }
    }
    private static final class ArmorModel extends TsrGeoModel<ChorusianAntennaeItem> {
        @Override public Identifier getModelResource(ChorusianAntennaeItem item) { return resource("chorantenna"); }
        @Override public Identifier getTextureResource(ChorusianAntennaeItem item) { return resource("textures/item/chorantennaealt.png"); }
        @Override public Identifier getAnimationResource(ChorusianAntennaeItem item) { return resource("chorantenna"); }
    }
}

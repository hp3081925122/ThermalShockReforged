package com.hp.thermalshockreforged.client.armor.fabricated;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoArmorRenderer;

import com.hp.thermalshockreforged.content.armor.ArmorContent;
import com.hp.thermalshockreforged.content.armor.fabricated.FabricatedArmorContent;
import com.hp.thermalshockreforged.content.armor.fabricated.FabricatedArmorItem;
import com.hp.thermalshockreforged.content.armor.fabricated.FabricatedArmorPayloads;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.minecraftforge.common.MinecraftForge;
import com.hp.thermalshockreforged.backport.Packets;

public final class FabricatedArmorClient {
    private static final Map<Integer, FabricatedArmorPayloads.Visual> VISUALS = new HashMap<>();
    private static ClientLevel currentLevel;
    private static final KeyMapping LAUNCH = new KeyMapping("key.thermal_shock_reforged.propulsion_boots_ability", 340, "key.categories.movement") {
        private boolean wasDown;
        @Override public void setDown(boolean down) {
            super.setDown(down);
            boolean pressed = down && !wasDown;
            wasDown = down;
            Minecraft client = Minecraft.getInstance();
            if (pressed && client.screen == null && client.player != null && client.getConnection() != null
                    && client.player.isSprinting() && (client.player.getItemBySlot(EquipmentSlot.FEET).is(FabricatedArmorContent.PROPULSION_BOOTS.get())
                    || client.player.getItemBySlot(EquipmentSlot.HEAD).is(ArmorContent.SCOUT_HELMET.get()))) {
                Packets.sendToServer(FabricatedArmorPayloads.Launch.INSTANCE);
            }
        }
    };

    private static final KeyMapping JUMP = new KeyMapping("key.thermal_shock_reforged.goopack_ability", 32, "key.categories.movement") {
        @Override public void setDown(boolean down) {
            boolean pressed = down && !isDown();
            super.setDown(down);
            Minecraft client = Minecraft.getInstance();
            if (pressed && client.screen == null && client.player != null && client.getConnection() != null
                    && client.player.getItemBySlot(EquipmentSlot.CHEST).is(ArmorContent.GOOPACK.get())) {
                Packets.sendToServer(FabricatedArmorPayloads.Jump.INSTANCE);
            }
        }
    };

    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(LAUNCH);
        event.register(JUMP);
    }

    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        for (var item : FabricatedArmorContent.ALL) event.registerItem(new Extension(), item.get());
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override public boolean isVisibleInInventory(MobEffectInstance effect) { return false; }
            @Override public boolean isVisibleInGui(MobEffectInstance effect) { return false; }
        }, FabricatedArmorContent.COOLDOWN_VISUAL.get());
        FabricatedArmorPayloads.clientVisuals = FabricatedArmorClient::receive;
        MinecraftForge.EVENT_BUS.addListener(FabricatedArmorClient::tick);
        MinecraftForge.EVENT_BUS.addListener(FabricatedArmorClient::logout);
    }

    private static void prepareLevel(ClientLevel level) {
        if (currentLevel == level) return;
        VISUALS.clear();
        for (var item : FabricatedArmorContent.ALL) item.get().clearInstances();
        currentLevel = level;
    }

    private static void receive(FabricatedArmorPayloads.Visual payload) {
        prepareLevel(Minecraft.getInstance().level);
        if (currentLevel == null) return;
        if (payload.active()) VISUALS.put(payload.entityId(), payload);
        else VISUALS.computeIfPresent(payload.entityId(), (id, active) -> active.uuid().equals(payload.uuid()) ? null : active);
    }

    private static void tick(ClientTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        Minecraft client = Minecraft.getInstance();
        LAUNCH.consumeClick();
        JUMP.consumeClick();
        prepareLevel(client.level);
        if (client.level == null || client.isPaused()) return;
        for (var item : FabricatedArmorContent.ALL) item.get().pruneInstances(client.level);
        var iterator = VISUALS.entrySet().iterator();
        while (iterator.hasNext()) {
            var visual = iterator.next().getValue();
            var entity = client.level.getEntity(visual.entityId());
            if (!(entity instanceof LivingEntity living) || !entity.getUUID().equals(visual.uuid()) || !entity.isAlive()) {
                iterator.remove();
                continue;
            }
            boolean emit = living.isInvisible() ? living.getRandom().nextInt(15) == 0 : living.getRandom().nextBoolean();
            if (!emit) continue;
            int color = visual.color();
            client.level.addParticle(ParticleTypes.ENTITY_EFFECT, living.getRandomX(.5), living.getRandomY(), living.getRandomZ(.5),
                    ((color >> 16) & 255) / 255.0, ((color >> 8) & 255) / 255.0, (color & 255) / 255.0);
        }
    }

    private static void logout(ClientPlayerNetworkEvent.LoggingOut event) { prepareLevel(null); }

    private static final class Extension implements IClientItemExtensions {
        private Renderer renderer;
        @Override public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            if (renderer == null) renderer = new Renderer();
            var item = (FabricatedArmorItem) stack.getItem();
            item.observeAnimation(entity, stack, slot, (stack.hasTag() ? stack.getTag().getString("geckoAnim") : ""));
            renderer.setCurrentItem(entity, stack, slot).applyEntityStats(original).applySlot(slot);
            return renderer;
        }
    }

    private static final class Renderer extends GeoArmorRenderer<FabricatedArmorItem> {
        private Renderer() { super(new Model()); }
        @Override public int getInstanceId(FabricatedArmorItem item) { return (int) item.renderInstance((LivingEntity) entityLiving, itemStack, armorSlot); }
        @Override public RenderType getRenderType(FabricatedArmorItem item, float partialTick, com.mojang.blaze3d.vertex.PoseStack pose, MultiBufferSource buffers, com.mojang.blaze3d.vertex.VertexConsumer vertices, int light, ResourceLocation texture) { return RenderType.entityTranslucent(texture); }
    }

    private static final class Model extends AnimatedGeoModel<FabricatedArmorItem> {
        @Override public ResourceLocation getModelResource(FabricatedArmorItem item) { return FabricatedArmorContent.id("geo/" + item.modelName() + ".geo.json"); }
        @Override public ResourceLocation getTextureResource(FabricatedArmorItem item) { return FabricatedArmorContent.id("textures/item/" + item.textureName() + ".png"); }
        @Override public ResourceLocation getAnimationResource(FabricatedArmorItem item) { return FabricatedArmorContent.id("animations/" + item.modelName() + ".animation.json"); }
    }
}

package com.hp.thermalshockreforged.client.weapons;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT)
public final class ExternalWeaponAnimationClient {
    private static final Set<String> SUPPORTED = Set.of("blinding_lantern", "bloodstone_halberd", "buzzsaw", "carbor_gl",
            "carborundum_halberd", "carborundum_spear", "cobalt_thermoblaster", "core_eject_flare_gun", "flintsteel_rifle",
            "hailfall", "hi_volt_lance", "jelly_umbrella", "legendary_jelly_umbrella", "liteprism_laser", "magnetic_crossbow",
            "net_launcher", "piston_gauntlet", "ruby_spear", "speleothem", "sylvia_rifle", "the_judge", "thistle_bow",
            "titanium_mace", "volcano", "zap_gauntlet", "zenith_crossbow", "zenith_thermoblaster");
    private static final java.util.Map<AnimationData, String> OBSERVED = new java.util.WeakHashMap<>();
    private static final String EXTERNAL = "thermal_shock_reforged:external";

    private ExternalWeaponAnimationClient() { }

    @SubscribeEvent
    public static void playerTick(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.START) return;
        var player = event.player;
        if (!player.getLevel().isClientSide) return;
        for (InteractionHand hand : InteractionHand.values()) {
            var stack = player.getItemInHand(hand);
            if (!(stack.getItem() instanceof GeoItem item)) continue;
            var id = Registry.ITEM.getKey(stack.getItem());
            if (!id.getNamespace().equals(ThermalShockReforged.MOD_ID) || !SUPPORTED.contains(id.getPath())) continue;
            long instance = GeoItem.getId(stack);
            if (instance == Long.MAX_VALUE) continue;
            var manager = item.getFactory().getOrCreateAnimationData((int) instance);
            String request = (stack.hasTag() ? stack.getTag().getString("geckoAnim") : "");
            if (observe(manager, request)) ThermalShockReforged.LOGGER.debug("External weapon animation requested: item={}, instance={}, hand={}, animation={}", id, instance, hand, request);
        }
    }

    static boolean observe(AnimationData manager, String request) {
        var controller = (ClipController<?>) manager.getAnimationControllers().get("procedure");
        if (controller == null || request.equals(OBSERVED.get(manager))) return false;
        OBSERVED.put(manager, request);
        if (request.isEmpty()) return false;
        if (request.equals("empty")) {
            controller.stopTriggeredAnimation();
            controller.markNeedsReload();
            return true;
        }
        var animation = new AnimationBuilder().playOnce(request);
        if (controller.matches(animation) && controller.isPlayingTriggeredAnimation()) return false;
        controller.stopTriggeredAnimation();
        controller.markNeedsReload();
        controller.triggerableAnim(EXTERNAL, animation);
        return controller.tryTriggerAnimation(EXTERNAL);
    }
}

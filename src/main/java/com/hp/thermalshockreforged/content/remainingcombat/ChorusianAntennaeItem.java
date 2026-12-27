package com.hp.thermalshockreforged.content.remainingcombat;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class ChorusianAntennaeItem extends ArmorItem implements GeoItem {
    private final CombatAnimationCache animations = new CombatAnimationCache(this);
    public ChorusianAntennaeItem() { super(RemainingCombatContent.ANTENNAE_MATERIAL, net.minecraft.world.entity.EquipmentSlot.HEAD, new Properties().durability(275)); }
    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level instanceof ServerLevel server) GeoItem.getOrAssignId(stack, server);
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("item.thermal_shock_reforged.chorusian_antennae_helmet.description_0"));
    }
    public void pruneAnimations() { animations.prune(); }
    public void clearAnimations() { animations.clear(); }
    @Override public void registerControllers(AnimationData controllers) {
        String[] previous = {"", ""};
        controllers.addAnimationController(new ClipController<>(this, "controller", 5, state -> previous[1].isEmpty()
                ? ClipController.play(state, new AnimationBuilder().loop("0")) : PlayState.STOP));
        controllers.addAnimationController(new ClipController<>(this, "procedureController", 5, state -> {
            ItemStack stack = ClipController.extra(state, net.minecraft.world.item.ItemStack.class);
            String request = stack == null ? "" : (stack.hasTag() ? stack.getTag().getString("geckoAnim") : "");
            if (request.equals("empty")) {
                if (!previous[1].isEmpty()) {
                    state.getController().markNeedsReload();
                    com.hp.thermalshockreforged.ThermalShockReforged.LOGGER.debug("External antennae armor animation cancelled: animation={}", previous[1]);
                }
                previous[0] = "";
                previous[1] = "";
                return PlayState.STOP;
            }
            if (!request.isEmpty() && !request.equals(previous[0])) {
                state.getController().markNeedsReload();
                state.getController().setAnimation(new AnimationBuilder().playOnce(request));
                previous[1] = request;
            } else if (state.getController().getAnimationState() == software.bernie.geckolib3.core.AnimationState.Stopped) previous[1] = "";
            previous[0] = request;
            return previous[1].isEmpty() ? PlayState.STOP : PlayState.CONTINUE;
        }));
    }
    @Override public AnimationFactory getFactory() { return animations; }
}

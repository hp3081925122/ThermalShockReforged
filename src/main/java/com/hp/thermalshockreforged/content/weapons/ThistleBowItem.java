package com.hp.thermalshockreforged.content.weapons;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import com.hp.thermalshockreforged.animation.AnimationSync;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.entity.projectile.ThistleBeamEntity;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class ThistleBowItem extends Item implements GeoItem {
    private final BoundedItemAnimationCache animations = new BoundedItemAnimationCache(this);

    public ThistleBowItem() {
        super(new Properties().durability(1000).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
        AnimationSync.registerItem(this);
    }

    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return false; }
    @Override public int getEnchantmentValue() { return 5; }
    @Override public int getUseDuration(ItemStack stack) { return 20; }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        fire(player, stack);
        return InteractionResultHolder.consume(stack);
    }

    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (wielder instanceof Player player) fire(player, stack);
        return false;
    }

    @Override public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        super.onUseTick(level, user, stack, remaining);
        if (user.getUseItem() == stack && user instanceof Player player) {
            HeldWeaponState.refreshNoMelee(user);
            fire(player, stack);
        }
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        super.inventoryTick(stack, level, holder, slot, selected);
        if (level instanceof ServerLevel server) GeoItem.getOrAssignId(stack, server);
        if (selected && holder instanceof LivingEntity living) HeldWeaponState.refreshNoMelee(living);
    }

    private void fire(Player player, ItemStack stack) {
        if (!(player.getLevel() instanceof ServerLevel level) || player.getCooldowns().isOnCooldown(this)) return;
        Item ammo = MaterialContent.items().get("light_round").get();
        if (!WeaponAmmo.has(player, ammo)) return;
        int emitted = ThistleBeamEntity.fireWeaponLine(level, player);
        if (emitted == 0) return;
        player.getCooldowns().addCooldown(this, 11);
        triggerAnim(player, GeoItem.getOrAssignId(stack, level), "procedure", "1");
        level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.NEUTRAL, 1, 1);
        level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_QUICK_CHARGE_1, SoundSource.NEUTRAL, 1, 1);
        WeaponAmmo.consume(player, ammo);
    }

    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        for (int line = 0; line < 4; line++) lines.add(Component.translatable("item." + ThermalShockReforged.MOD_ID + ".thistle_bow.description_" + line));
        lines.add(Component.translatable("tooltip.thermal_shock_reforged.weapon.light_rounds"));
    }

    public void pruneAnimations() { animations.prune(); }
    public void clearAnimations() { animations.clear(); }

    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP).triggerableAnim("1", new AnimationBuilder().playOnce("1"));
        controllers.addAnimationController(procedure);
        controllers.addAnimationController(new ClipController<>(this, "idle", 0, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("0"))));
    }

    @Override public AnimationFactory getFactory() { return animations; }
}

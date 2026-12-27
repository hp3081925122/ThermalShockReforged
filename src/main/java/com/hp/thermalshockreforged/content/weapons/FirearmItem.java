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
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class FirearmItem extends Item implements GeoItem {
    private final boolean hailfall;
    private final BoundedItemAnimationCache animations = new BoundedItemAnimationCache(this);
    public FirearmItem(boolean hailfall) {
        super(new Properties().durability(hailfall ? 1000 : 920).fireResistant().rarity(Rarity.UNCOMMON));
        this.hailfall = hailfall; AnimationSync.registerItem(this);
    }
    public boolean isHailfall() { return hailfall; }
    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return false; }
    @Override public int getEnchantmentValue() { return 5; }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return hailfall ? UseAnim.BOW : super.getUseAnimation(stack); }
    @Override public int getUseDuration(ItemStack stack) { return hailfall ? 60 : super.getUseDuration(stack); }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!hailfall) return super.use(level, player, hand);
        ItemStack stack = player.getItemInHand(hand);
        if (!WeaponAmmo.has(player, MaterialContent.items().get("light_round").get())) {
            fire(player, stack);
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        fire(player, stack);
        return InteractionResultHolder.consume(stack);
    }
    @Override public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        super.onUseTick(level, user, stack, remaining);
        if (hailfall && user.getUseItem() == stack && user instanceof Player player) {
            HeldWeaponState.refreshNoMelee(user);
            fire(player, stack);
            if (!WeaponAmmo.has(player, MaterialContent.items().get("light_round").get())) player.stopUsingItem();
        }
    }
    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND; fire(wielder, stack); return false; }
    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level instanceof ServerLevel server) GeoItem.getOrAssignId(stack, server);
        if (selected && entity instanceof LivingEntity living) {
            HeldWeaponState.refreshNoMelee(living);
            if (hailfall && living.isUsingItem()) fire(living, stack);
        }
    }
    private void fire(LivingEntity wielder, ItemStack stack) {
        if (!(wielder instanceof Player player) || !(player.getLevel() instanceof ServerLevel server) || player.getCooldowns().isOnCooldown(this)) return;
        Item ammo = MaterialContent.items().get("light_round").get();
        if (!WeaponAmmo.has(player, ammo)) {
            server.playSound(null, player.blockPosition(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.NEUTRAL, 1, 5); return;
        }
        var bullet = (hailfall ? WeaponContent.HAILFALL_BULLET : WeaponContent.FLINTSTEEL_RIFLE_BULLET).get().create(server);
        if (bullet == null) return;
        bullet.setOwner(player); bullet.setBaseDamage(hailfall ? .2F : 1); bullet.setSilent(true); bullet.setCritArrow(false);
        bullet.setPos(player.getX(), player.getY() + 1.5, player.getZ());
        var look = player.getLookAngle(); bullet.shoot(look.x, look.y, look.z, 6, hailfall ? 2 : 0);
        if (!server.addFreshEntity(bullet)) return;
        player.getCooldowns().addCooldown(this, hailfall ? 2 : 11);
        triggerAnim(player, GeoItem.getOrAssignId(stack, server), "procedure", "1");
        server.playSound(null, player.blockPosition(), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, hailfall ? "misc_gun_2" : "flint_gun_25")), SoundSource.NEUTRAL, 1, hailfall ? .75F : 1 + server.random.nextInt(2));
        if (!hailfall) RifleCycleSoundEntity.submit(server, player.getX(), player.getY(), player.getZ());
        if (!hailfall || server.random.nextDouble() < .7) WeaponAmmo.consume(player, ammo);
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable(hailfall ? "tooltip.thermal_shock_reforged.weapon.cryo" : "tooltip.thermal_shock_reforged.weapon.pyro"));
        if (hailfall) lines.add(Component.translatable("tooltip.thermal_shock_reforged.weapon.select_fire"));
        lines.add(Component.translatable("tooltip.thermal_shock_reforged.weapon.moderate_speed")); lines.add(Component.translatable("tooltip.thermal_shock_reforged.weapon.light_rounds"));
        if (hailfall) lines.add(Component.translatable("tooltip.thermal_shock_reforged.weapon.ammo_saving"));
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

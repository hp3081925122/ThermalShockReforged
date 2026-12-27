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
import com.hp.thermalshockreforged.entity.projectile.ThermoblasterBulletBase;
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

public final class ThermoblasterItem extends Item implements GeoItem {
    private final boolean zenith;
    private final BoundedItemAnimationCache animations = new BoundedItemAnimationCache(this);
    public ThermoblasterItem(boolean zenith) {
        super(new Properties().durability(1400).rarity(Rarity.UNCOMMON));
        this.zenith = zenith; AnimationSync.registerItem(this);
    }
    public boolean isZenith() { return zenith; }
    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return false; }
    @Override public int getEnchantmentValue() { return 5; }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!zenith) return super.use(level, player, hand);
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        if (!WeaponAmmo.has(player, MaterialContent.items().get("specialized_round").get())) {
            fire(player, stack, true);
            return InteractionResultHolder.fail(stack);
        }
        fire(player, stack, true);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        fire(wielder, stack, !zenith && !wielder.isUnderWater());
        return false;
    }
    private void fire(LivingEntity wielder, ItemStack stack, boolean shotgun) {
        if (!(wielder instanceof Player player) || !(player.getLevel() instanceof ServerLevel server) || player.getCooldowns().isOnCooldown(this)) return;
        Item ammo = MaterialContent.items().get("specialized_round").get();
        if (!WeaponAmmo.has(player, ammo)) {
            server.playSound(null, player.blockPosition(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.NEUTRAL, 1, 5);
            return;
        }
        long instance = GeoItem.getOrAssignId(stack, server);
        if (shotgun) {
            for (int pellet = 0; pellet < 6; pellet++) ThermoblasterBulletBase.fireWeaponShot(server, player, player.getUUID(), player.position().add(0, 1.5, 0), player.getLookAngle(), true, .8F);
            triggerAnim(player, instance, "procedure", "2");
            server.playSound(null, player.blockPosition(), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "thermoblasterspreadfire")), SoundSource.NEUTRAL, 1, 1);
        } else if (!ThermoblasterBurstEntity.submit(server, player, instance, zenith)) return;
        player.getCooldowns().addCooldown(this, shotgun ? 20 : 10);
        WeaponAmmo.consume(player, ammo);
        ThermalShockReforged.LOGGER.debug("Thermoblaster fired: player={}, zenith={}, shotgun={}, instance={}", player.getUUID(), zenith, shotgun, instance);
    }
    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level instanceof ServerLevel server) GeoItem.getOrAssignId(stack, server);
        if (selected && entity instanceof LivingEntity living) HeldWeaponState.refreshNoMelee(living);
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        for (int line = 0; line < 4; line++) lines.add(Component.translatable("item.thermal_shock_reforged." + (zenith ? "zenith_thermoblaster" : "cobalt_thermoblaster") + ".description_" + line));
    }
    public void pruneAnimations() { animations.prune(); }
    public void clearAnimations() { animations.clear(); }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP);
        for (String clip : List.of("1", "2", "3")) procedure.triggerableAnim(clip, new AnimationBuilder().playOnce(clip));
        controllers.addAnimationController(procedure);
        controllers.addAnimationController(new ClipController<>(this, "idle", 0, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("0"))));
    }
    @Override public AnimationFactory getFactory() { return animations; }
}

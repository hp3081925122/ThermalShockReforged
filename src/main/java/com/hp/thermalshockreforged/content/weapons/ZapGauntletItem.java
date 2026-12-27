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
import com.hp.thermalshockreforged.entity.ZapWarningEntity;
import com.hp.thermalshockreforged.entity.sanctum.SanctumContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;

public final class ZapGauntletItem extends Item implements GeoItem {
    private final BoundedItemAnimationCache animations = new BoundedItemAnimationCache(this);
    public ZapGauntletItem() {
        super(new Properties().durability(1000).rarity(Rarity.UNCOMMON));
        AnimationSync.registerItem(this);
    }
    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return false; }
    @Override public int getEnchantmentValue() { return 5; }
    @Override public int getUseDuration(ItemStack stack) { return 20; }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("tooltip.thermal_shock_reforged.weapon.hitscan"));
        lines.add(Component.translatable("tooltip.thermal_shock_reforged.weapon.slow_speed"));
        lines.add(Component.translatable("tooltip.thermal_shock_reforged.weapon.specialized_rounds"));
        lines.add(Component.translatable("item.thermal_shock_reforged.zap_gauntlet.description_3"));
    }
    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level instanceof ServerLevel server) GeoItem.getOrAssignId(stack, server);
        if (selected && entity instanceof LivingEntity living) HeldWeaponState.refreshNoMelee(living);
    }
    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (!(wielder.getLevel() instanceof ServerLevel server) || wielder instanceof Player player && player.getCooldowns().isOnCooldown(this)) return false;
        Item ammo = MaterialContent.items().get("specialized_round").get();
        if (wielder instanceof Player player && !WeaponAmmo.has(player, ammo)) {
            server.playSound(null, player.blockPosition(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.NEUTRAL, 1, 5);
            return false;
        }
        var eyes = wielder.getEyePosition();
        var look = wielder.getViewVector(1);
        var prerequisite = server.clip(new ClipContext(eyes, eyes.add(look.scale(12)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, wielder));
        if (server.isEmptyBlock(prerequisite.getBlockPos())) return false;
        if (wielder instanceof Player player) player.getCooldowns().addCooldown(this, 90);
        var impact = server.clip(new ClipContext(eyes, eyes.add(look.scale(10)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, wielder)).getBlockPos();
        var zap = ZapWarningEntity.spawn(server, impact.above(), wielder.getUUID(), 10, false);
        if (zap != null) zap.setYRot(server.random.nextFloat() * 360);
        server.sendParticles(SanctumContent.TURQ_EXPLODE.get(), impact.getX(), impact.getY() + 1, impact.getZ(), 1, .001, .001, .001, 0);
        server.playSound(null, wielder.blockPosition(), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "laser_fires")), SoundSource.PLAYERS, 1, 1);
        triggerAnim(wielder, GeoItem.getOrAssignId(stack, server), "procedure", "2");
        if (wielder instanceof Player player && !player.getAbilities().instabuild) {
            WeaponAmmo.consume(player, ammo);
            ThermalShockReforged.LOGGER.debug("Zap Gauntlet fired: player={}, hand={}, ammo={}", player.getUUID(), hand, ammo);
        }
        return false;
    }
    public void pruneAnimations() { animations.prune(); }
    public void clearAnimations() { animations.clear(); }
    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP);
        for (String clip : List.of("1", "2")) procedure.triggerableAnim(clip, new AnimationBuilder().playOnce(clip));
        controllers.addAnimationController(procedure);
        controllers.addAnimationController(new ClipController<>(this, "idle", 0, state -> procedure.isPlayingTriggeredAnimation() ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("0"))));
    }
    @Override public AnimationFactory getFactory() { return animations; }
}

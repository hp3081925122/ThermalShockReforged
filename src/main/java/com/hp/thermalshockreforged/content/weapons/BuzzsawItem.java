package com.hp.thermalshockreforged.content.weapons;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import com.hp.thermalshockreforged.animation.AnimationSync;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class BuzzsawItem extends Item implements GeoItem {
    private final BoundedItemAnimationCache animations = new BoundedItemAnimationCache(this);
    public BuzzsawItem() {
        super(new Properties().durability(1350).rarity(Rarity.UNCOMMON));
        AnimationSync.registerItem(this);
    }
    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return false; }
    @Override public int getEnchantmentValue() { return 5; }
    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (!wielder.isAlive() || wielder instanceof Player player && player.getCooldowns().isOnCooldown(this)) return false;
        if (wielder.getLevel().isClientSide) {
            if (wielder instanceof Player player) player.getCooldowns().addCooldown(this, 11);
            var look = wielder.getLookAngle();
            wielder.setDeltaMovement(new Vec3(look.x, .1, look.z)); wielder.hasImpulse = true;
            return false;
        }
        if (!(wielder.getLevel() instanceof ServerLevel server)) return false;
        var sweep = BuzzsawSweepEntity.submit(server, wielder);
        if (sweep == null) return false;
        if (wielder instanceof Player player) player.getCooldowns().addCooldown(this, 11);
        triggerAnim(wielder, GeoItem.getOrAssignId(stack, server), "procedure", "1");
        server.playSound(null, wielder.blockPosition(), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "buzzsaw")), SoundSource.NEUTRAL, .7F, 1);
        var look = wielder.getLookAngle();
        wielder.setDeltaMovement(new Vec3(look.x, .1, look.z)); wielder.hasImpulse = true; wielder.hurtMarked = true;
        sweep.cut(server, wielder);
        server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, wielder.getX(), wielder.getY(), wielder.getZ(), 0, 0, .1, 0, 1);
        ThermalShockReforged.LOGGER.debug("Buzzsaw sweep started: owner={}, entityId={}, hand={}, task={}", wielder.getUUID(), wielder.getId(), hand, sweep.getUUID());
        return false;
    }
    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level instanceof ServerLevel server) GeoItem.getOrAssignId(stack, server);
        if (selected && entity instanceof LivingEntity living) HeldWeaponState.refreshNoMelee(living);
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        for (int line = 0; line < 2; line++) lines.add(Component.translatable("item.thermal_shock_reforged.buzzsaw.description_" + line));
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

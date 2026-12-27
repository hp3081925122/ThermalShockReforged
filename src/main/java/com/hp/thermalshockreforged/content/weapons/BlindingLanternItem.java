package com.hp.thermalshockreforged.content.weapons;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import com.hp.thermalshockreforged.animation.AnimationSync;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

import com.hp.thermalshockreforged.content.status.StatusContent;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class BlindingLanternItem extends Item implements GeoItem {
    private static final ResourceLocation SOUND = new ResourceLocation("thermal_shock_reforged", "lanternflashattack");
    private final BoundedItemAnimationCache animations = new BoundedItemAnimationCache(this);

    public BlindingLanternItem() {
        super(new Properties().durability(565).rarity(Rarity.UNCOMMON));
        AnimationSync.registerItem(this);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return false; }

    @Override
    public int getEnchantmentValue() { return 6; }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("tooltip.thermal_shock_reforged.blinding_lantern.effect"));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level instanceof ServerLevel server) GeoItem.getOrAssignId(stack, server);
        if (selected && entity instanceof LivingEntity living) HeldWeaponState.refreshNoMelee(living);
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (!(wielder.getLevel() instanceof ServerLevel server)
                || wielder instanceof Player player && player.getCooldowns().isOnCooldown(this)) return false;
        if (wielder instanceof Player player) player.getCooldowns().addCooldown(this, 265);
        triggerAnim(wielder, GeoItem.getOrAssignId(stack, server), "procedure", "1");
        var origin = wielder.position();
        server.sendParticles(ParticleTypes.FLASH, origin.x, origin.y, origin.z, 45, 5, 5, 5, 0.3);
        server.playSound(null, wielder.blockPosition(), Registry.SOUND_EVENT.get(SOUND), SoundSource.NEUTRAL, 1, 1);
        for (Entity target : server.getEntitiesOfClass(Entity.class, new AABB(origin, origin).inflate(6),
                candidate -> candidate != wielder && !(candidate instanceof net.minecraft.world.entity.item.ItemEntity) && !(candidate instanceof ExperienceOrb) && !(candidate instanceof TamableAnimal pet && pet.isTame()))
                .stream().sorted(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(origin))).toList()) {
            target.hurt(net.minecraft.world.damagesource.DamageSource.GENERIC, 3);
            if (target instanceof LivingEntity living) living.addEffect(new MobEffectInstance(StatusContent.STUNNED.get(), 60, 1, false, false));
        }
        return false;
    }

    public void pruneAnimations() { animations.prune(); }
    public void clearAnimations() { animations.clear(); }

    @Override
    public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP)
                .triggerableAnim("1", new AnimationBuilder().playOnce("1"));
        controllers.addAnimationController(procedure);
        controllers.addAnimationController(new ClipController<>(this, "idle", 0, state -> procedure.isPlayingTriggeredAnimation()
                ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("0"))));
    }

    @Override
    public AnimationFactory getFactory() { return animations; }
}

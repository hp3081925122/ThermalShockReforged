package com.hp.thermalshockreforged.content.bio;

import com.hp.thermalshockreforged.content.remainingcombat.AnimatedCombatItem;
import com.hp.thermalshockreforged.content.weapons.WeaponAmmo;
import com.hp.thermalshockreforged.entity.projectile.ThistleBeamEntity;
import com.hp.thermalshockreforged.mixin.ArrowPiercingAccess;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animation.*;
import com.hp.thermalshockreforged.compat.LegacyAnimationController;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.object.PlayState;

public final class SurstrommingItem extends AnimatedCombatItem {
    public SurstrommingItem() { super(com.hp.thermalshockreforged.ModRegistration.item().durability(200).enchantable(5).rarity(Rarity.UNCOMMON)); }
    @Override public String modelName() { return "surstromming"; }
    @Override public String textureName() { return "surstromming"; }
    @Override public ItemUseAnimation getUseAnimation(ItemStack stack) { return ItemUseAnimation.BOW; }
    @Override public int getUseDuration(ItemStack stack, LivingEntity user) { return 60; }

    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder, InteractionHand hand) {
        if (!(wielder instanceof Player player) || !(player.level() instanceof ServerLevel server)
                || player.getCooldowns().isOnCooldown(stack) || !WeaponAmmo.consume(player, BioContent.item("specialized_round"))) return false;
        player.getCooldowns().addCooldown(stack, 5);
        triggerAnim(player, GeoItem.getOrAssignId(stack, server), "procedure", "2");
        server.playSound(null, player.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.NEUTRAL, .7F, 3);
        stack.hurtAndBreak(1, player, hand);
        var look = player.getLookAngle();
        var origin = player.getEyePosition();
        var particle = BuiltInRegistries.PARTICLE_TYPE.getValue(BioContent.id("poison_burst"));
        for (int i = 1; i <= 4; i++) {
            var pos = origin.add(look.scale(i));
            if (particle instanceof SimpleParticleType burst) server.sendParticles(burst, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
            var beam = new ThistleBeamEntity(player, server);
            beam.setPos(pos);
            beam.setBaseDamage(8);
            beam.setSilent(true);
            beam.setCritArrow(false);
            ((ArrowPiercingAccess)(Object)beam).thermalShockReforged$setPierceLevel((byte)2);
            beam.shoot(look.x, look.y, look.z, 1, 0);
            server.addFreshEntity(beam);
        }
        return false;
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        for (int i = 0; i < 3; i++) lines.accept(Component.translatable("item.thermal_shock_reforged.surstromming.description_" + i));
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        var procedure = new LegacyAnimationController<>(this, "procedure", 0, state -> PlayState.STOP)
                .triggerableAnim("2", RawAnimation.begin().thenPlay("2"));
        controllers.add(procedure);
        controllers.add(new LegacyAnimationController<>(this, "idle", 0, state -> procedure.isPlayingTriggeredAnimation()
                ? PlayState.STOP : state.setAndContinue(RawAnimation.begin().thenLoop("0"))));
    }
}

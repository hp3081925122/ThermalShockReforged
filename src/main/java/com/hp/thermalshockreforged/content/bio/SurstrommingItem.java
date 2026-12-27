package com.hp.thermalshockreforged.content.bio;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;

import com.hp.thermalshockreforged.content.remainingcombat.AnimatedCombatItem;
import com.hp.thermalshockreforged.content.weapons.WeaponAmmo;
import com.hp.thermalshockreforged.entity.projectile.ThistleBeamEntity;
import com.hp.thermalshockreforged.mixin.ArrowPiercingAccess;
import java.util.List;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

public final class SurstrommingItem extends AnimatedCombatItem {
    public SurstrommingItem() { super(new Properties().durability(200).rarity(Rarity.UNCOMMON)); }
    @Override public String modelName() { return "surstromming"; }
    @Override public String textureName() { return "surstromming"; }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BOW; }
    @Override public int getUseDuration(ItemStack stack) { return 60; }
    @Override public int getEnchantmentValue() { return 5; }

    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (!(wielder instanceof Player player) || !(player.getLevel() instanceof ServerLevel server)
                || player.getCooldowns().isOnCooldown(this) || !WeaponAmmo.consume(player, BioContent.item("specialized_round"))) return false;
        player.getCooldowns().addCooldown(this, 5);
        triggerAnim(player, GeoItem.getOrAssignId(stack, server), "procedure", "2");
        server.playSound(null, player.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.NEUTRAL, .7F, 3);
        stack.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(hand));
        var look = player.getLookAngle();
        var origin = player.getEyePosition();
        var particle = Registry.PARTICLE_TYPE.get(BioContent.id("poison_burst"));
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

    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        for (int i = 0; i < 3; i++) lines.add(Component.translatable("item.thermal_shock_reforged.surstromming.description_" + i));
    }

    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP)
                .triggerableAnim("2", new AnimationBuilder().playOnce("2"));
        controllers.addAnimationController(procedure);
        controllers.addAnimationController(new ClipController<>(this, "idle", 0, state -> procedure.isPlayingTriggeredAnimation()
                ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("0"))));
    }
}

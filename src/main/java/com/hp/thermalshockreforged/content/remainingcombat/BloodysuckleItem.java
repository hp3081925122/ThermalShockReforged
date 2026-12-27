package com.hp.thermalshockreforged.content.remainingcombat;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;

import com.hp.thermalshockreforged.content.hyper.BloodysuckleBeam;
import com.hp.thermalshockreforged.content.weapons.HeldWeaponState;
import com.hp.thermalshockreforged.entity.labmachinist.SylviaRifleItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class BloodysuckleItem extends AnimatedCombatItem {
    public BloodysuckleItem() {
        super(new Properties().durability(920).rarity(Rarity.UNCOMMON));
    }

    @Override public String modelName() { return "bloodysuckle"; }
    @Override public String textureName() { return "bloodysuckle"; }
    @Override public float getDestroySpeed(ItemStack stack, BlockState state) { return 4; }

    @Override public void registerControllers(AnimationData controllers) {
        var procedure = new ClipController<>(this, "procedure", 0, state -> PlayState.STOP)
                .triggerableAnim("1", new AnimationBuilder().playOnce("1"))
                .triggerableAnim("2", new AnimationBuilder().playOnce("2"));
        controllers.addAnimationController(procedure);
        controllers.addAnimationController(new ClipController<>(this, "idle", 0, state -> procedure.isPlayingTriggeredAnimation()
                ? PlayState.STOP : ClipController.play(state, new AnimationBuilder().loop("0"))));
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity owner, int slot, boolean selected) {
        super.inventoryTick(stack, level, owner, slot, selected);
        if (selected && owner instanceof LivingEntity living && !level.isClientSide) refreshSpear(living);
    }

    private void refreshSpear(LivingEntity living) {
        if (living instanceof Player player && player.getCooldowns().isOnCooldown(this)) HeldWeaponState.refreshNoMelee(living, 3, 20);
        else HeldWeaponState.refreshReach(living, 3);
    }

    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder) {
        InteractionHand hand = wielder.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (wielder.getLevel() instanceof ServerLevel server && !(wielder instanceof Player player && player.getCooldowns().isOnCooldown(this))) {
            animate(wielder, stack);
            server.playSound(null, wielder.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 1, 3);
        }
        return false;
    }

    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, victim, attacker);
        if (victim.getLevel() instanceof ServerLevel server) {
            refreshSpear(victim);
            if (SylviaRifleItem.addCharge(attacker, 45) >= 6) {
                server.playSound(null, victim.blockPosition(), SoundEvents.SCULK_CLICKING, SoundSource.NEUTRAL, 1, 3);
                server.playSound(null, victim.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 1, 3);
            }
        }
        return result;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            int charge = SylviaRifleItem.charge(player);
            if (charge < 6 || player.getCooldowns().isOnCooldown(this)) {
                server.playSound(null, player.blockPosition(), SoundEvents.SCULK_CATALYST_BREAK, SoundSource.NEUTRAL, .7F, 3);
                return InteractionResultHolder.fail(stack);
            }
            player.getCooldowns().addCooldown(this, 60);
            triggerAnim(player, GeoItem.getOrAssignId(stack, server), "procedure", "2");
            server.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.NEUTRAL, .7F, 3);
            BloodysuckleBeam.fire(server, player, charge);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        for (int i = 0; i < 4; i++) lines.add(Component.translatable(getDescriptionId() + ".description_" + i));
    }
    @Override public com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute, AttributeModifier> getDefaultAttributeModifiers(net.minecraft.world.entity.EquipmentSlot slot) {
        if (slot != net.minecraft.world.entity.EquipmentSlot.MAINHAND) return super.getDefaultAttributeModifiers(slot);
        return com.google.common.collect.ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 2, AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.4, AttributeModifier.Operation.ADDITION));
    }
}

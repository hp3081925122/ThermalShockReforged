package com.hp.thermalshockreforged.content.remainingcombat;

import com.hp.thermalshockreforged.content.hyper.BloodysuckleBeam;
import com.hp.thermalshockreforged.content.weapons.HeldWeaponState;
import com.hp.thermalshockreforged.entity.labmachinist.SylviaRifleItem;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.hp.thermalshockreforged.compat.LegacyAnimationController;
import com.geckolib.animatable.manager.AnimatableManager;

public final class BloodysuckleItem extends AnimatedCombatItem {
    public BloodysuckleItem() {
        super(com.hp.thermalshockreforged.ModRegistration.item().durability(920).rarity(Rarity.UNCOMMON).attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()));
    }

    @Override public String modelName() { return "bloodysuckle"; }
    @Override public String textureName() { return "bloodysuckle"; }
    @Override public float getDestroySpeed(ItemStack stack, BlockState state) { return 4; }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        var procedure = new LegacyAnimationController<>(this, "procedure", 0, state -> PlayState.STOP)
                .triggerableAnim("1", RawAnimation.begin().thenPlay("1"))
                .triggerableAnim("2", RawAnimation.begin().thenPlay("2"));
        controllers.add(procedure);
        controllers.add(new LegacyAnimationController<>(this, "idle", 0, state -> procedure.isPlayingTriggeredAnimation()
                ? PlayState.STOP : state.setAndContinue(RawAnimation.begin().thenLoop("0"))));
    }

    @Override public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, EquipmentSlot slot) {
        super.inventoryTick(stack, level, owner, slot);
        if (slot == EquipmentSlot.MAINHAND && owner instanceof LivingEntity living) refreshSpear(living, stack);
    }

    private void refreshSpear(LivingEntity living, ItemStack stack) {
        if (living instanceof Player player && player.getCooldowns().isOnCooldown(stack)) HeldWeaponState.refreshNoMelee(living, 3, 20);
        else HeldWeaponState.refreshReach(living, 3);
    }

    @Override public boolean onEntitySwing(ItemStack stack, LivingEntity wielder, InteractionHand hand) {
        if (wielder.level() instanceof ServerLevel server && !(wielder instanceof Player player && player.getCooldowns().isOnCooldown(stack))) {
            animate(wielder, stack);
            server.playSound(null, wielder.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 1, 3);
        }
        return false;
    }

    @Override public void hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
        super.hurtEnemy(stack, victim, attacker);
        if (victim.level() instanceof ServerLevel server) {
            refreshSpear(victim, stack);
            if (SylviaRifleItem.addCharge(attacker, 45) >= 6) {
                server.playSound(null, victim.blockPosition(), SoundEvents.SCULK_CLICKING, SoundSource.NEUTRAL, 1, 3);
                server.playSound(null, victim.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 1, 3);
            }
        }
    }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            int charge = SylviaRifleItem.charge(player);
            if (charge < 6 || player.getCooldowns().isOnCooldown(stack)) {
                server.playSound(null, player.blockPosition(), SoundEvents.SCULK_CATALYST_BREAK, SoundSource.NEUTRAL, .7F, 3);
                return InteractionResult.FAIL;
            }
            player.getCooldowns().addCooldown(stack, 60);
            triggerAnim(player, GeoItem.getOrAssignId(stack, server), "procedure", "2");
            server.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.NEUTRAL, .7F, 3);
            BloodysuckleBeam.fire(server, player, charge);
        }
        return InteractionResult.SUCCESS;
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltipAdder, flag);
        for (int i = 0; i < 4; i++) tooltipAdder.accept(Component.translatable(getDescriptionId() + ".description_" + i));
    }
}

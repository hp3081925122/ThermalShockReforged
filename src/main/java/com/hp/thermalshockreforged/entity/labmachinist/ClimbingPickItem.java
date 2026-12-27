package com.hp.thermalshockreforged.entity.labmachinist;

import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

public final class ClimbingPickItem extends Item {
    private final boolean jelly;
    public ClimbingPickItem(boolean jelly) {
        super(new Properties().durability(jelly ? 1200 : 870)); this.jelly = jelly;
    }
    @Override public float getDestroySpeed(ItemStack stack, BlockState state) { return 1.6F; }
    @Override public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer(); if (player == null || player.getLevel().dimension().location().equals(LabContent.id("aqeron")) || player.isShiftKeyDown() || player.getCooldowns().isOnCooldown(this) || context.getClickedFace().getAxis() == Direction.Axis.Y) return InteractionResult.PASS;
        player.setDeltaMovement(0, jelly ? .7 : .4, 0);
        player.hasImpulse = true;
        if (!context.getLevel().isClientSide) player.hurtMarked = true;
        var pos = context.getClickedPos();
        if (context.getLevel().isClientSide) { context.getLevel().playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.CALCITE_BREAK, SoundSource.NEUTRAL, 1, 1, false); context.getLevel().playLocalSound(pos.getX(), pos.getY(), pos.getZ(), jelly ? Registry.SOUND_EVENT.get(LabContent.id("jellyumbrelladeploy")) : SoundEvents.RABBIT_JUMP, SoundSource.NEUTRAL, jelly ? .8F : 1, jelly ? 3 : 1, false); }
        player.getCooldowns().addCooldown(this, jelly ? 8 : 5); return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) { stack.hurtAndBreak(1, attacker, broken -> broken.broadcastBreakEvent(EquipmentSlot.MAINHAND)); return true; }
    @Override public com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute, AttributeModifier> getDefaultAttributeModifiers(net.minecraft.world.entity.EquipmentSlot slot) {
        if (slot != net.minecraft.world.entity.EquipmentSlot.MAINHAND) return super.getDefaultAttributeModifiers(slot);
        return com.google.common.collect.ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 2, AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", -2.4, AttributeModifier.Operation.ADDITION));
    }
}

package com.hp.thermalshockreforged.content.remainingcombat;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.content.weapons.WeaponContent;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.*;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class ClawSickleItem extends HoeItem {
    private static final Tier TIER = new Tier() {
        @Override public int getUses() { return 1200; }
        @Override public float getSpeed() { return 10; }
        @Override public float getAttackDamageBonus() { return 4.5F; }
        @Override public int getLevel() { return 3; }
        @Override public int getEnchantmentValue() { return 21; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(MaterialContent.items().get("beetle_claw").get(), MaterialContent.items().get("ferrum_ingot").get()); }
    };
    public ClawSickleItem() { super(TIER, 0, -2, new Properties()); }
    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (selected && entity instanceof LivingEntity living) RemainingCombatState.refreshNoKnockback(living);
    }
    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, victim, attacker);
        if (!victim.getLevel().isClientSide && victim != attacker) {
            var existing = victim.getEffect(WeaponContent.SICKLE_WOUND.get());
            int amplifier = existing == null ? 0 : existing.getAmplifier() + 1;
            victim.addEffect(new MobEffectInstance(WeaponContent.SICKLE_WOUND.get(), 20, amplifier));
            var applied = victim.getEffect(WeaponContent.SICKLE_WOUND.get());
            if (applied != null && applied.getAmplifier() >= 2) {
                victim.removeEffect(WeaponContent.SICKLE_WOUND.get());
                ThermalShockReforged.LOGGER.debug("Claw sickle wound burst committed: attacker={}, victim={}, appliedAmplifier={}", attacker.getUUID(), victim.getUUID(), applied.getAmplifier());
                victim.getLevel().playSound(null, victim.blockPosition(), Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "sickle_slash")), SoundSource.NEUTRAL, 1, 1);
                float bonus = attacker.getMainHandItem().is(RemainingCombatContent.CLAW_SICKLE.get()) ? 12 : attacker.getMainHandItem().is(WeaponContent.STRATOSILVER_SICKLE.get()) ? 14 : 10;
                var credit = attacker instanceof net.minecraft.world.entity.player.Player ? attacker : null;
                victim.hurt(com.hp.thermalshockreforged.content.ModDamageTypes.source("generic", credit, credit), bonus);
            }
        }
        return result;
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        for (int line = 0; line < 3; line++) lines.add(Component.translatable("item.thermal_shock_reforged.claw_sickle.description_" + line));
    }
}

package com.hp.thermalshockreforged.content.weapons;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.*;

import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.sounds.SoundSource;

public final class SickleItem extends HoeItem {
    @Override public com.google.common.collect.Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(net.minecraft.world.entity.EquipmentSlot slot) {
        var base = super.getDefaultAttributeModifiers(slot);
        if (slot != net.minecraft.world.entity.EquipmentSlot.MAINHAND) return base;
        return com.google.common.collect.ImmutableMultimap.<Attribute, AttributeModifier>builder().putAll(base)
                .put(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(java.util.UUID.fromString("ce3d4902-30e6-4dfb-90c1-b49497091492"), "sickle_attack_knockback", -1, AttributeModifier.Operation.MULTIPLY_TOTAL)).build();
    }

    private final String id;
    public SickleItem(String id, int durability, float speed, String repair) {
        this(id, durability, speed, repair, 4, 21);
    }
    public SickleItem(String id, int durability, float speed, String repair, float damage, int enchantmentValue) {
        this(id, new SickleTier(durability, speed, repair, damage, enchantmentValue));
    }
    private SickleItem(String id, Tier tier) {
        super(tier, 0, id.equals("sweetspice_sickle") ? -1.2F : -2, new Properties());
        this.id = id;
    }
    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, victim, attacker);
        if (!victim.getLevel().isClientSide && victim != attacker) {
            boolean sweet = id.equals("sweetspice_sickle");
            var wound = victim.getEffect(WeaponContent.SICKLE_WOUND.get());
            int level = wound == null ? 0 : wound.getAmplifier() + 1;
            victim.addEffect(new MobEffectInstance(WeaponContent.SICKLE_WOUND.get(), sweet ? 30 : 20, level));
            var applied = victim.getEffect(WeaponContent.SICKLE_WOUND.get());
            if (applied != null && applied.getAmplifier() >= 2) {
                victim.removeEffect(WeaponContent.SICKLE_WOUND.get());
                ThermalShockReforged.LOGGER.debug("Sickle wound burst committed: attacker={}, victim={}, appliedAmplifier={}", attacker.getUUID(), victim.getUUID(), applied.getAmplifier());
                if (sweet) {
                    var drop = new net.minecraft.world.entity.item.ItemEntity(victim.getLevel(), victim.getX(), victim.getY(), victim.getZ(),
                            new ItemStack(com.hp.thermalshockreforged.content.hyper.HyperContent.GUMDROP.get()));
                    drop.setPickUpDelay(4);
                    victim.getLevel().addFreshEntity(drop);
                    victim.getLevel().playSound(null, victim.blockPosition(), net.minecraft.sounds.SoundEvents.HONEY_BLOCK_PLACE, SoundSource.NEUTRAL, .5F, -3);
                    return result;
                }
                var sound = Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "sickle_slash"));
                victim.getLevel().playSound(null, victim.blockPosition(), sound, SoundSource.NEUTRAL, 1, 1);
                var credit = attacker instanceof net.minecraft.world.entity.player.Player ? attacker : null;
                victim.hurt(com.hp.thermalshockreforged.content.ModDamageTypes.source("generic", credit, credit), attacker.getMainHandItem().is(WeaponContent.STRATOSILVER_SICKLE.get()) ? 14 : 10);
            }
        }
        return result;
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("item." + ThermalShockReforged.MOD_ID + "." + id + ".description_0"));
        lines.add(Component.translatable("item." + ThermalShockReforged.MOD_ID + "." + id + ".description_1"));
        if (id.equals("stratosilver_sickle") || id.equals("sweetspice_sickle")) lines.add(Component.translatable("item." + ThermalShockReforged.MOD_ID + "." + id + ".description_2"));
    }
    private record SickleTier(int durability, float speed, String repair, float damage, int enchantmentValue) implements Tier {
        @Override public int getUses() { return durability; }
        @Override public float getSpeed() { return speed; }
        @Override public float getAttackDamageBonus() { return damage; }
        @Override public int getLevel() { return 3; }
        @Override public int getEnchantmentValue() { return enchantmentValue; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(Registry.ITEM.get(new ResourceLocation(ThermalShockReforged.MOD_ID, repair))); }
    }
    public static final class WoundEffect extends MobEffect {
        public WoundEffect() { super(MobEffectCategory.HARMFUL, -52429); }
    }
}

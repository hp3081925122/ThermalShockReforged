package com.hp.thermalshockreforged.content.bio;

import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

final class BiosamplerItem extends Item {
    BiosamplerItem() { super(new Properties().durability(160)); }

    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, victim, attacker);
        if (!(victim.getLevel() instanceof ServerLevel level) || victim.hasEffect(MobEffects.WEAKNESS)) return result;
        var id = Registry.ENTITY_TYPE.getKey(victim.getType());
        if (!id.getNamespace().equals(com.hp.thermalshockreforged.ThermalShockReforged.MOD_ID)) return result;
        String cell = switch (id.getPath()) {
            case "sentrarius", "slickpede" -> "sentrapede";
            case "pondler", "trilobite", "chilloo", "probosker" -> id.getPath();
            case "razorwing", "ruby_armoured_razorwing", "blood_armoured_razorwing", "butterbug" -> "razorwing";
            case "willograde" -> "roly_poly";
            case "glastrekker", "armoured_glastrekker" -> "glastrekker";
            default -> null;
        };
        if (cell == null) return result;
        stack.hurtAndBreak(1, attacker, broken -> broken.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        var drop = new ItemEntity(level, victim.getX(), victim.getY(), victim.getZ(), new ItemStack(BioContent.item(cell + "_cell")));
        drop.setPickUpDelay(10);
        level.addFreshEntity(drop);
        victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, cell.equals("pondler") ? 2000 : 24000));
        level.playSound(null, victim.blockPosition(), Registry.SOUND_EVENT.get(BioContent.id("sampling")), SoundSource.NEUTRAL, 1, 1);
        return result;
    }
}

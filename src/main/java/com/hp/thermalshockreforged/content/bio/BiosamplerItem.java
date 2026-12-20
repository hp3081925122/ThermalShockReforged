package com.hp.thermalshockreforged.content.bio;

import net.minecraft.core.registries.BuiltInRegistries;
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
    BiosamplerItem() { super(com.hp.thermalshockreforged.ModRegistration.item().durability(160)); }

    @Override public void hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
        super.hurtEnemy(stack, victim, attacker);
        if (!(victim.level() instanceof ServerLevel level) || victim.hasEffect(MobEffects.WEAKNESS)) return;
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
        if (!id.getNamespace().equals(com.hp.thermalshockreforged.ThermalShockReforged.MOD_ID)) return;
        String cell = switch (id.getPath()) {
            case "sentrarius", "slickpede" -> "sentrapede";
            case "pondler", "trilobite", "chilloo", "probosker" -> id.getPath();
            case "razorwing", "ruby_armoured_razorwing", "blood_armoured_razorwing", "butterbug" -> "razorwing";
            case "willograde" -> "roly_poly";
            case "glastrekker", "armoured_glastrekker" -> "glastrekker";
            default -> null;
        };
        if (cell == null) return;
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
        var drop = new ItemEntity(level, victim.getX(), victim.getY(), victim.getZ(), new ItemStack(BioContent.item(cell + "_cell")));
        drop.setPickUpDelay(10);
        level.addFreshEntity(drop);
        victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, cell.equals("pondler") ? 2000 : 24000));
        level.playSound(null, victim.blockPosition(), BuiltInRegistries.SOUND_EVENT.getValue(BioContent.id("sampling")), SoundSource.NEUTRAL, 1, 1);
    }
}

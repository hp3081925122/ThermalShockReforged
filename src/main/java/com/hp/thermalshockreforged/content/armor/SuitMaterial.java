package com.hp.thermalshockreforged.content.armor;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public record SuitMaterial(Map<Part, Integer> defense, int enchantment, SoundEvent sound, Supplier<Ingredient> repair,
                           ResourceLocation texture, float toughness, float resistance) implements ArmorMaterial {
    public enum Part {
        HELMET(EquipmentSlot.HEAD, 11), CHESTPLATE(EquipmentSlot.CHEST, 16),
        LEGGINGS(EquipmentSlot.LEGS, 15), BOOTS(EquipmentSlot.FEET, 13);

        public final EquipmentSlot slot;
        private final int durability;

        Part(EquipmentSlot slot, int durability) { this.slot = slot; this.durability = durability; }
        public int getDurability(int multiplier) { return durability * multiplier; }
        public String getName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    @Override public int getDurabilityForSlot(EquipmentSlot slot) {
        for (Part part : Part.values()) if (part.slot == slot) return part.durability;
        throw new IllegalArgumentException(slot.toString());
    }
    @Override public int getDefenseForSlot(EquipmentSlot slot) {
        for (Part part : Part.values()) if (part.slot == slot) return defense.getOrDefault(part, 0);
        return 0;
    }
    @Override public int getEnchantmentValue() { return enchantment; }
    @Override public SoundEvent getEquipSound() { return sound; }
    @Override public Ingredient getRepairIngredient() { return repair.get(); }
    @Override public String getName() { return texture.toString(); }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return resistance; }
}

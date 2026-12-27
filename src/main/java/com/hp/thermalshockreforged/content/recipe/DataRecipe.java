package com.hp.thermalshockreforged.content.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

public interface DataRecipe extends Recipe<net.minecraft.world.Container>, RecipeCodec.Identified<DataRecipe> {
    @Override default boolean matches(net.minecraft.world.Container input, Level level) { return false; }
    @Override default ItemStack assemble(net.minecraft.world.Container input) { return getResultItem().copy(); }
    @Override default boolean canCraftInDimensions(int width, int height) { return false; }
    @Override default ItemStack getResultItem() { return ItemStack.EMPTY; }
    @Override default boolean isSpecial() { return true; }
    @Override default boolean isIncomplete() { return false; }
}

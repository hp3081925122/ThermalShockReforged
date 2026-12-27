package com.hp.thermalshockreforged.content.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record TransmutationRecipe(Ingredient ingredient, ItemStack result, net.minecraft.resources.ResourceLocation recipeId) implements DataRecipe {
    public TransmutationRecipe(Ingredient ingredient, ItemStack result) {
        this(ingredient, result, RecipeContent.id("generated/transmutationrecipe"));
    }

    @Override public net.minecraft.resources.ResourceLocation getId() { return recipeId; }
    @Override public TransmutationRecipe withId(net.minecraft.resources.ResourceLocation id) {
        return new TransmutationRecipe(ingredient, result, id);
    }

    public static final MapCodec<TransmutationRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            RecipeCodec.INGREDIENT.fieldOf("ingredient").forGetter(TransmutationRecipe::ingredient),
            com.hp.thermalshockreforged.content.recipe.RecipeCodec.STACK.fieldOf("result").forGetter(TransmutationRecipe::result)
    ).apply(instance, TransmutationRecipe::new));

    public static TransmutationRecipe find(Level level, ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (var holder : RecipeContent.TRANSMUTATION.all(level)) if (holder.ingredient.test(stack)) return holder;
        return null;
    }

    @Override public ItemStack getResultItem() { return result; }
    @Override public RecipeSerializer<?> getSerializer() { return RecipeContent.TRANSMUTATION.serializer().get(); }
    @Override public RecipeType<?> getType() { return RecipeContent.TRANSMUTATION.type().get(); }
}

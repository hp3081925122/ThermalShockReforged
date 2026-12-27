package com.hp.thermalshockreforged.content.recipe;

import com.hp.thermalshockreforged.content.bio.BioFusion;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

// 原版数据包配方只用于展示，机器本身还要按调谐器、概率和失败产物结算。
public record BiofusingRecipe(List<Ingredient> ingredients, ItemStack output, BioFusion rule, net.minecraft.resources.ResourceLocation recipeId) implements DataRecipe {
    public BiofusingRecipe(List<Ingredient> ingredients, ItemStack output, BioFusion rule) {
        this(ingredients, output, rule, RecipeContent.id("generated/biofusingrecipe"));
    }

    @Override public net.minecraft.resources.ResourceLocation getId() { return recipeId; }
    @Override public BiofusingRecipe withId(net.minecraft.resources.ResourceLocation id) {
        return new BiofusingRecipe(ingredients, output, rule, id);
    }

    public static final MapCodec<BiofusingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            RecipeCodec.INGREDIENT.listOf().comapFlatMap(list -> list.size() == 2 ? DataResult.success(list)
                    : DataResult.error("Biofusing needs two ingredients"), values -> values).fieldOf("ingredients").forGetter(BiofusingRecipe::ingredients),
            com.hp.thermalshockreforged.content.recipe.RecipeCodec.STACK.fieldOf("output").forGetter(BiofusingRecipe::output)
    ).apply(instance, (inputs, result) -> new BiofusingRecipe(inputs, result, null)));

    public BiofusingRecipe(BioFusion rule) {
        this(List.of(rule.first(), rule.second()), rule.result(), rule);
    }

    @Override public NonNullList<Ingredient> getIngredients() {
        var list = NonNullList.<Ingredient>create();
        list.addAll(ingredients);
        return list;
    }
    @Override public ItemStack getResultItem() { return output.copy(); }
    @Override public boolean canCraftInDimensions(int width, int height) { return true; }
    @Override public RecipeSerializer<?> getSerializer() { return RecipeContent.BIOFUSING.serializer().get(); }
    @Override public RecipeType<?> getType() { return RecipeContent.BIOFUSING.type().get(); }
}

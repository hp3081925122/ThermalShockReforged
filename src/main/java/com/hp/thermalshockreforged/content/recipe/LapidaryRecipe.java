package com.hp.thermalshockreforged.content.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

public record LapidaryRecipe(Ingredient ingredient, Optional<net.minecraft.resources.ResourceLocation> lootTable, Optional<ItemStack> result, RecipeSound sound, float extraRollChance, float springlingChance, Optional<ResourceLocation> advancement, net.minecraft.resources.ResourceLocation recipeId) implements DataRecipe {
    public LapidaryRecipe(Ingredient ingredient, Optional<net.minecraft.resources.ResourceLocation> lootTable, Optional<ItemStack> result, RecipeSound sound, float extraRollChance, float springlingChance, Optional<ResourceLocation> advancement) {
        this(ingredient, lootTable, result, sound, extraRollChance, springlingChance, advancement, RecipeContent.id("generated/lapidaryrecipe"));
    }

    @Override public net.minecraft.resources.ResourceLocation getId() { return recipeId; }
    @Override public LapidaryRecipe withId(net.minecraft.resources.ResourceLocation id) {
        return new LapidaryRecipe(ingredient, lootTable, result, sound, extraRollChance, springlingChance, advancement, id);
    }

    public static final MapCodec<LapidaryRecipe> CODEC = RecordCodecBuilder.<LapidaryRecipe>mapCodec(instance -> instance.group(
            RecipeCodec.INGREDIENT.fieldOf("ingredient").forGetter(LapidaryRecipe::ingredient),
            net.minecraft.resources.ResourceLocation.CODEC.optionalFieldOf("loot_table").forGetter(LapidaryRecipe::lootTable),
            com.hp.thermalshockreforged.content.recipe.RecipeCodec.STACK.optionalFieldOf("result").forGetter(LapidaryRecipe::result),
            RecipeSound.CODEC.fieldOf("sound").forGetter(LapidaryRecipe::sound),
            Codec.floatRange(0, 1).optionalFieldOf("extra_roll_chance", 0F).forGetter(LapidaryRecipe::extraRollChance),
            Codec.floatRange(0, 1).optionalFieldOf("springling_chance", 0F).forGetter(LapidaryRecipe::springlingChance),
            ResourceLocation.CODEC.optionalFieldOf("advancement").forGetter(LapidaryRecipe::advancement)
    ).apply(instance, LapidaryRecipe::new)).flatXmap(recipe -> {
        if (recipe.lootTable.isPresent() != recipe.result.isPresent()) return DataResult.success(recipe);
        return DataResult.error("Lapidary recipe needs exactly one of loot_table or result");
    }, DataResult::success);

    public static LapidaryRecipe find(Level level, ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (var holder : RecipeContent.LAPIDARY.all(level)) if (holder.ingredient.test(stack)) return holder;
        return null;
    }

    @Override public ItemStack getResultItem() { return result.orElse(ItemStack.EMPTY); }
    @Override public RecipeSerializer<?> getSerializer() { return RecipeContent.LAPIDARY.serializer().get(); }
    @Override public RecipeType<?> getType() { return RecipeContent.LAPIDARY.type().get(); }
}

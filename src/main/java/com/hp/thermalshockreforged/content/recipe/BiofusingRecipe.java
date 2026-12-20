package com.hp.thermalshockreforged.content.recipe;

import com.hp.thermalshockreforged.content.bio.BioFusion;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

// 原版数据包配方只用于展示，机器本身还要按调谐器、概率和失败产物结算。
public record BiofusingRecipe(List<Ingredient> ingredients, ItemStackTemplate output, BioFusion rule) implements DataRecipe {
    public static final MapCodec<BiofusingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.listOf().validate(list -> list.size() == 2 ? DataResult.success(list)
                    : DataResult.error(() -> "Biofusing needs two ingredients")).fieldOf("ingredients").forGetter(BiofusingRecipe::ingredients),
            ItemStackTemplate.CODEC.fieldOf("output").forGetter(BiofusingRecipe::output)
    ).apply(instance, (inputs, result) -> new BiofusingRecipe(inputs, result, null)));

    public BiofusingRecipe(BioFusion rule) {
        this(List.of(rule.first(), rule.second()), ItemStackTemplate.fromNonEmptyStack(rule.result()), rule);
    }

    @Override public RecipeSerializer<BiofusingRecipe> getSerializer() { return RecipeContent.BIOFUSING.serializer().get(); }
    @Override public RecipeType<BiofusingRecipe> getType() { return RecipeContent.BIOFUSING.type().get(); }
}

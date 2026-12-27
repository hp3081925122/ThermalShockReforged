package com.hp.thermalshockreforged.content.recipe;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class RecipeCodec<T extends Recipe<?> & RecipeCodec.Identified<?>> implements RecipeSerializer<T> {
    public interface Identified<T> { T withId(ResourceLocation id); }
    private final Codec<T> codec;
    public RecipeCodec(MapCodec<T> fields) { codec = fields.codec(); }

    public static final Codec<ItemStack> STACK = RecordCodecBuilder.<ItemStack>create(builder -> builder.group(
            Registry.ITEM.byNameCodec().fieldOf("id").forGetter(ItemStack::getItem),
            Codec.intRange(1, 99).optionalFieldOf("count", 1).forGetter(ItemStack::getCount)
    ).apply(builder, ItemStack::new)).comapFlatMap(stack -> stack.isEmpty() || stack.getCount() > stack.getMaxStackSize()
            ? DataResult.error("Invalid output stack") : DataResult.success(stack), stack -> stack);

    public static final Codec<Ingredient> INGREDIENT = Codec.PASSTHROUGH.comapFlatMap(value -> {
        Ingredient ingredient = Ingredient.fromJson(value.convert(JsonOps.INSTANCE).getValue());
        return ingredient.isEmpty() ? DataResult.error("Empty ingredient") : DataResult.success(ingredient);
    }, ingredient -> new Dynamic<>(JsonOps.INSTANCE, ingredient.toJson()));

    @SuppressWarnings("unchecked")
    private T identify(ResourceLocation id, T recipe) { return (T) recipe.withId(id); }

    @Override public T fromJson(ResourceLocation id, JsonObject json) {
        return identify(id, codec.parse(JsonOps.INSTANCE, json).getOrThrow(false, error -> {
            throw new com.google.gson.JsonSyntaxException(id + " " + error);
        }));
    }

    @Override public T fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        return identify(id, buffer.readWithCodec(codec));
    }

    @Override public void toNetwork(FriendlyByteBuf buffer, T recipe) {
        buffer.writeWithCodec(codec, recipe);
    }
}

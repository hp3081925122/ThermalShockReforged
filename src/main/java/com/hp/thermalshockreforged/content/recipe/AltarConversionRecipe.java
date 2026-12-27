package com.hp.thermalshockreforged.content.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

public record AltarConversionRecipe(Holder<Block> core, List<Holder<Block>> altars, net.minecraft.resources.ResourceLocation lootTable, net.minecraft.resources.ResourceLocation recipeId) implements DataRecipe {
    public AltarConversionRecipe(Holder<Block> core, List<Holder<Block>> altars, net.minecraft.resources.ResourceLocation lootTable) {
        this(core, altars, lootTable, RecipeContent.id("generated/altarconversionrecipe"));
    }

    @Override public net.minecraft.resources.ResourceLocation getId() { return recipeId; }
    @Override public AltarConversionRecipe withId(net.minecraft.resources.ResourceLocation id) {
        return new AltarConversionRecipe(core, altars, lootTable, id);
    }

    public static final MapCodec<AltarConversionRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Registry.BLOCK.holderByNameCodec().fieldOf("core").forGetter(AltarConversionRecipe::core),
            Registry.BLOCK.holderByNameCodec().listOf().comapFlatMap(list -> list.isEmpty() || list.size() > 64 ? com.mojang.serialization.DataResult.error("Invalid altar count") : com.mojang.serialization.DataResult.success(list), list -> list).fieldOf("altars").forGetter(AltarConversionRecipe::altars),
            net.minecraft.resources.ResourceLocation.CODEC.fieldOf("loot_table").forGetter(AltarConversionRecipe::lootTable)
    ).apply(instance, AltarConversionRecipe::new));

    public static AltarConversionRecipe find(Level level, Block core, BlockState altar) {
        for (var holder : RecipeContent.ALTAR_CONVERSION.all(level)) {
            var recipe = holder;
            if (recipe.core.value() != core) continue;
            for (var block : recipe.altars) if (altar.is(block.value())) return recipe;
        }
        return null;
    }

    @Override public RecipeSerializer<?> getSerializer() { return RecipeContent.ALTAR_CONVERSION.serializer().get(); }
    @Override public RecipeType<?> getType() { return RecipeContent.ALTAR_CONVERSION.type().get(); }
}

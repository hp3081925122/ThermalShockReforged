package com.hp.thermalshockreforged.backport;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class TemplateUpgrade extends ShapelessRecipe {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registry.RECIPE_SERIALIZER_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final RegistryObject<RecipeSerializer<TemplateUpgrade>> SERIALIZER =
            SERIALIZERS.register("zenith_upgrade", Serializer::new);

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    private TemplateUpgrade(ShapelessRecipe recipe) {
        super(recipe.getId(), recipe.getGroup(), recipe.getResultItem(), recipe.getIngredients());
        if (getIngredients().size() != 3)
            throw new JsonParseException("Zenith upgrade requires equipment, material and template: " + getId());
    }

    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER.get(); }

    @Override public ItemStack assemble(CraftingContainer input) {
        // 配方文件的第一项标识原装备，玩家可以把它放在任意格。
        var equipment = getIngredients().get(0);
        for (int slot = 0; slot < input.getContainerSize(); slot++) {
            var original = input.getItem(slot);
            if (!equipment.test(original)) continue;
            var result = super.assemble(input);
            if (original.hasTag()) result.setTag(original.getTag().copy());
            return result;
        }
        return ItemStack.EMPTY;
    }

    private static final class Serializer implements RecipeSerializer<TemplateUpgrade> {
        @Override public TemplateUpgrade fromJson(ResourceLocation id, JsonObject json) {
            return new TemplateUpgrade(SHAPELESS_RECIPE.fromJson(id, json));
        }

        @Override public TemplateUpgrade fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new TemplateUpgrade(SHAPELESS_RECIPE.fromNetwork(id, buffer));
        }

        @Override public void toNetwork(FriendlyByteBuf buffer, TemplateUpgrade recipe) {
            SHAPELESS_RECIPE.toNetwork(buffer, recipe);
        }
    }
}

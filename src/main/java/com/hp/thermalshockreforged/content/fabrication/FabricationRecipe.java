package com.hp.thermalshockreforged.content.fabrication;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import com.hp.thermalshockreforged.content.recipe.RecipeCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public final class FabricationRecipe implements Recipe<FabricationRecipe.Input>, RecipeCodec.Identified<FabricationRecipe> {
    public record Cost(Holder<Item> item, int count) {
        public static final Codec<Cost> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                net.minecraft.core.Registry.ITEM.holderByNameCodec().fieldOf("item").forGetter(Cost::item),
                Codec.intRange(1, 4096).fieldOf("count").forGetter(Cost::count)
        ).apply(instance, Cost::new));

        public Cost {
            if (new ItemStack(item).isEmpty() || count < 1 || count > 4096) throw new IllegalArgumentException("Invalid fabrication cost");
        }
        public boolean matches(ItemStack stack) { return stack.is(item.value()) && stack.getCount() >= count; }
    }

    public static final class Input extends net.minecraft.world.SimpleContainer {
        public Input(List<ItemStack> materials, ItemStack energy) {
            super(materials.size() + 1);
            for (int i = 0; i < materials.size(); i++) setItem(i, materials.get(i).copy());
            setItem(materials.size(), energy.copy());
        }

        public ItemStack energy() { return getItem(getContainerSize() - 1); }
    }

    private final ResourceLocation id;
    @Override public ResourceLocation getId() { return id; }
    @Override public FabricationRecipe withId(ResourceLocation id) { return new FabricationRecipe(materials, energy, result, id); }

    private final List<Cost> materials;
    private final Cost energy;
    private final ItemStack result;
    private final Map<Item, Integer> totals;

    public FabricationRecipe(List<Cost> materials, Cost energy, ItemStack result) {
        this(materials, energy, result, new ResourceLocation("thermal_shock_reforged", "generated/fabrication"));
    }

    private FabricationRecipe(List<Cost> materials, Cost energy, ItemStack result, ResourceLocation id) {
        this.id = id;
        if (materials.isEmpty() || materials.size() > 64 || result.isEmpty()) throw new IllegalArgumentException("Invalid fabrication recipe");
        this.materials = List.copyOf(materials);
        this.energy = energy;
        this.result = result.copy();
        var counts = new LinkedHashMap<Item, Integer>();
        for (var cost : materials) counts.merge(cost.item().value(), cost.count(), Integer::sum);
        totals = Map.copyOf(counts);
    }

    private static boolean plain(ItemStack stack) {
        return !stack.isDamaged() && !stack.isEnchanted() && !stack.hasCustomHoverName();
    }

    public int[] removalPlan(Input input) {
        if (!energy.matches(input.energy())) return null;
        int[] plan = new int[input.getContainerSize() - 1];
        for (var cost : totals.entrySet()) {
            int remaining = cost.getValue();
            for (int pass = 0; pass < 2 && remaining > 0; pass++) {
                for (int slot = 0; slot < plan.length && remaining > 0; slot++) {
                    var stack = input.getItem(slot);
                    if (!stack.is(cost.getKey()) || (pass == 0) != plain(stack)) continue;
                    int take = Math.min(remaining, stack.getCount() - plan[slot]);
                    if (take > 0) {
                        plan[slot] += take;
                        remaining -= take;
                    }
                }
            }
            if (remaining > 0) return null;
        }
        return plan;
    }

    public int energyCount() { return energy.count(); }
    public List<Cost> materials() { return materials; }
    public Cost energy() { return energy; }
    @Override public boolean matches(Input input, Level level) { return removalPlan(input) != null; }
    @Override public ItemStack assemble(Input input) { return result.copy(); }
    @Override public ItemStack getResultItem() { return result.copy(); }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean isIncomplete() { return false; }
    @Override public RecipeSerializer<?> getSerializer() { return FabricationContent.SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return FabricationContent.TYPE.get(); }
    @Override public NonNullList<ItemStack> getRemainingItems(Input input) { return NonNullList.withSize(input.getContainerSize(), ItemStack.EMPTY); }
    @Override public NonNullList<Ingredient> getIngredients() {
        var ingredients = NonNullList.<Ingredient>create();
        for (var cost : materials) ingredients.add(Ingredient.of(cost.item().value()));
        return ingredients;
    }

    public static final class Serializer extends RecipeCodec<FabricationRecipe> {
        private static final Codec<List<Cost>> MATERIALS_CODEC = Cost.CODEC.listOf().comapFlatMap(costs ->
                costs.isEmpty() || costs.size() > 64 ? DataResult.error("Fabrication needs 1 to 64 material entries") : DataResult.success(costs), values -> values);
        private static final MapCodec<FabricationRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                MATERIALS_CODEC.fieldOf("materials").forGetter(recipe -> recipe.materials),
                Cost.CODEC.fieldOf("energy").forGetter(recipe -> recipe.energy),
                com.hp.thermalshockreforged.content.recipe.RecipeCodec.STACK.fieldOf("result").forGetter(recipe -> recipe.result)
        ).apply(instance, FabricationRecipe::new));
        public Serializer() { super(CODEC); }
    }
}

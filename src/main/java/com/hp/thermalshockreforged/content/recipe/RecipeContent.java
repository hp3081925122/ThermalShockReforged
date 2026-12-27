package com.hp.thermalshockreforged.content.recipe;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class RecipeContent {
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registry.RECIPE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registry.RECIPE_SERIALIZER_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final Kind<TransmutationRecipe> TRANSMUTATION = kind("transmutation", TransmutationRecipe.CODEC);
    public static final Kind<ExtractionRecipe> EXTRACTION = kind("extraction", ExtractionRecipe.CODEC);
    public static final Kind<CentrifugeRecipe> CENTRIFUGE = kind("centrifuge", CentrifugeRecipe.CODEC);
    public static final Kind<LapidaryRecipe> LAPIDARY = kind("lapidary", LapidaryRecipe.CODEC);
    public static final Kind<AltarConversionRecipe> ALTAR_CONVERSION = kind("altar_conversion", AltarConversionRecipe.CODEC);
    public static final Kind<AssemblerRecipe> ASSEMBLER = kind("assembler", AssemblerRecipe.CODEC);
    public static final Kind<NpcTradeRecipe> NPC_TRADE = kind("npc_trade", NpcTradeRecipe.CODEC);

    public static final Kind<BiofusingRecipe> BIOFUSING = kind("biofusing_recipe_type", BiofusingRecipe.CODEC);

    private RecipeContent() { }

    private static <T extends DataRecipe> Kind<T> kind(String name, MapCodec<T> codec) {
        var id = new ResourceLocation(ThermalShockReforged.MOD_ID, name);
        RegistryObject<RecipeSerializer<T>> serializer = SERIALIZERS.register(name, () -> new RecipeCodec<>(codec));
        RegistryObject<RecipeType<T>> type = TYPES.register(name, () -> RecipeType.simple(id));
        return new Kind<>(type, serializer);
    }

    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        SERIALIZERS.register(bus);
    }

    public record Kind<T extends DataRecipe>(RegistryObject<RecipeType<T>> type, RegistryObject<RecipeSerializer<T>> serializer) {
        public List<T> all(Level level) {
            var list = new ArrayList<>(level.getRecipeManager().getAllRecipesFor(type.get()));
            list.sort(Comparator.comparing((T holder) -> holder.getId().toString()));
            return list;
        }

        public T get(Level level, ResourceLocation id) {
            var holder = level.getRecipeManager().byKey(id).orElse(null);
            if (holder == null || holder.getType() != type.get()) return null;
            @SuppressWarnings("unchecked") T recipe = (T) holder;
            return recipe;
        }
    }
}

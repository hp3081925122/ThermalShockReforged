package com.hp.thermalshockreforged.content.fabrication;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class FabricationContent {
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registry.RECIPE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registry.RECIPE_SERIALIZER_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<RecipeType<FabricationRecipe>> TYPE = TYPES.register("fabrication", () -> RecipeType.simple(new ResourceLocation(ThermalShockReforged.MOD_ID, "fabrication")));
    public static final RegistryObject<RecipeSerializer<FabricationRecipe>> SERIALIZER = SERIALIZERS.register("fabrication", FabricationRecipe.Serializer::new);

    private FabricationContent() { }
    public static void register(IEventBus bus) {
        TYPES.register(bus);
        SERIALIZERS.register(bus);
    }
}

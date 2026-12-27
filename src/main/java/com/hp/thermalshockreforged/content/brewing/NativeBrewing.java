package com.hp.thermalshockreforged.content.brewing;

import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.content.decor.geo.GeoDecorContent;
import com.hp.thermalshockreforged.content.decor.geo.GeoDecorKind;
import com.hp.thermalshockreforged.content.status.StatusContent;
import com.hp.thermalshockreforged.content.terrain.TerrainContent;
import com.hp.thermalshockreforged.content.utility.UtilityContent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.MinecraftForge;

public final class NativeBrewing {
    private NativeBrewing() { }

    public static void register(net.minecraftforge.eventbus.api.IEventBus bus) {
        bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(NativeBrewing::recipes));
    }

    private static void recipes() {
        net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(Ingredient.of(UtilityContent.LOQUE_MILK_BOTTLE.get()), Ingredient.of(Items.COCOA_BEANS), new ItemStack(StatusContent.COCOA.get()));
        net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(Ingredient.of(Items.GLASS_BOTTLE), Ingredient.of(UtilityContent.LOQUE_MILK.get()), new ItemStack(UtilityContent.LOQUE_MILK_BOTTLE.get()));
        net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(Ingredient.of(Items.GLASS_BOTTLE), Ingredient.of(material("starfruit_item")), new ItemStack(GeoDecorContent.item(GeoDecorKind.BOTTLE_OF_STARLIGHT)));
        net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(Ingredient.of(Items.GLASS_BOTTLE), Ingredient.of(material("lunalemon_item")), new ItemStack(GeoDecorContent.item(GeoDecorKind.BOTTLE_OF_LUNARLIGHT)));
        net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(Ingredient.of(material("icy_snowcone")), Ingredient.of(material("starfruit_item")), new ItemStack(material("starry_snowcone")));
        net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(Ingredient.of(material("icy_snowcone")), Ingredient.of(material("lunalemon_item")), new ItemStack(material("lunar_snowcone")));
        net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(Ingredient.of(material("icy_snowcone")), Ingredient.of(material("barbubble_melon_slice")), new ItemStack(material("fizzy_snowcone")));
        com.hp.thermalshockreforged.mixin.BrewingAccess.invokeAddMix(Potions.AWKWARD, TerrainContent.BREATHER_SPONGE.get().asItem(), Potions.WATER_BREATHING);
        com.hp.thermalshockreforged.mixin.BrewingAccess.invokeAddMix(Potions.AWKWARD, material("bioelectric_cell"), StatusContent.ELECTRIFYING.get());
        net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(Ingredient.of(material("dew_bottle")), Ingredient.of(material("hearth_honey")), net.minecraft.world.item.alchemy.PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.REGENERATION));
    }

    private static Item material(String id) { return MaterialContent.items().get(id).get(); }
}

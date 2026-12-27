package com.hp.thermalshockreforged.content.music;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MusicContent {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Item> AZURE_GREY = disc("azure_grey", "thermal_shock_reforged:azure_grey_disc", 9, 5000, Rarity.RARE);
    public static final RegistryObject<Item> PHOBOS_LAMENT = disc("phobos_lament", "thermal_shock_reforged:phobosdisc", 0, 3900, Rarity.RARE);
    public static final RegistryObject<Item> PETRICHOR = disc("petrichor", "thermal_shock_reforged:petrichordisc", 6, 5000, Rarity.RARE);
    public static final RegistryObject<Item> TRAMPLING_FLOWERS = disc("trampling_flowers", "thermal_shock_reforged:spinebreaking_disc", 8, 5000, Rarity.RARE);
    public static final RegistryObject<Item> FLOOR_33 = disc("floor_33", "thermal_shock_reforged:floor33disc", 7, 3900, Rarity.RARE);
    public static final RegistryObject<Item> HANAHAKI = disc("hanahaki", "thermal_shock_reforged:hanahaki_disc", 8, 5000, Rarity.RARE);
    public static final RegistryObject<Item> ARCTIC_WARMTH_LEGACY = disc("arctic_warmth_legacy", "thermal_shock_reforged:loq_disc_legacy_01", 15, 3580, Rarity.EPIC);
    public static final RegistryObject<Item> ARCTIC_WARMTH = disc("arctic_warmth", "thermal_shock_reforged:loq_disc_01", 1, 3580, Rarity.RARE);
    public static final RegistryObject<Item> BOUNDLESS = disc("boundless", "thermal_shock_reforged:loq_disc_02", 2, 4120, Rarity.RARE);
    public static final RegistryObject<Item> HARD_THERMOLOGY_SHOCK = disc("hard_thermology_shock", "thermal_shock_reforged:loqbossdisc01", 15, 3900, Rarity.RARE);
    public static final RegistryObject<Item> RAINBOW_COAST = disc("rainbow_coast", "thermal_shock_reforged:loq_disc_05", 5, 3900, Rarity.RARE);
    public static final RegistryObject<Item> SOMEPLACE = disc("someplace", "thermal_shock_reforged:loq_disc_someplace_26", 3, 2860, Rarity.RARE);
    public static final RegistryObject<Item> STRANGERS_THEME = disc("strangers_theme", "thermal_shock_reforged:strangerdisc", 0, 4500, Rarity.RARE);
    public static final RegistryObject<Item> THE_ORGAN_ORGAN = disc("the_organ_organ", "thermal_shock_reforged:organ_disc", 9, 5000, Rarity.RARE);
    public static final RegistryObject<Item> THREE_THREE_DISC = disc("three_three_disc", "thermal_shock_reforged:disc33", 4, 4080, Rarity.RARE);
    public static final RegistryObject<Item> SOMEPLACE_LEGACY = disc("someplace_legacy", "thermal_shock_reforged:loq_disc_03", 3, 2860, Rarity.RARE);
    public static final RegistryObject<Item> FOUR_FOUR_DISC = disc("four_four_disc", "thermal_shock_reforged:loq_disc_44", 4, 4080, Rarity.RARE);
    public static final RegistryObject<Item> FROSTBITE_HYPERDRIVE = disc("frostbite_hyperdrive", "thermal_shock_reforged:sopel_disc", 10, 5000, Rarity.RARE);

    private static RegistryObject<Item> disc(String id, String sound, int signal, int ticks, Rarity rarity) {
        ResourceLocation location = new ResourceLocation(sound);
        return ITEMS.register(id, () -> new RecordItem(signal, () -> ForgeRegistries.SOUND_EVENTS.getValue(location),
                new Item.Properties().stacksTo(1).rarity(rarity), ticks));
    }

    public static void register(IEventBus bus) { ITEMS.register(bus); }
}

package com.hp.thermalshockreforged.content.armor;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import com.hp.thermalshockreforged.content.armor.SuitMaterial;
import com.hp.thermalshockreforged.content.armor.SuitMaterial.Part;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ArmorContent {
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> PURPLE_SPARKLE = PARTICLES.register("purple_sparkle", () -> new net.minecraft.core.particles.SimpleParticleType(false));
    public static final List<RegistryObject<GeoSetArmorItem>> RUBY = new ArrayList<>();
    public static final List<RegistryObject<GeoSetArmorItem>> CARBORUNDUM = new ArrayList<>();
    public static final List<RegistryObject<GeoSetArmorItem>> RUBY_ZENITH = new ArrayList<>();
    public static final List<RegistryObject<GeoSetArmorItem>> BLOOD_ZENITH = new ArrayList<>();
    public static final List<RegistryObject<GeoSetArmorItem>> BLOOD = new ArrayList<>();
    public static final List<RegistryObject<GeoSetArmorItem>> SENTRY = new ArrayList<>();
    public static final List<RegistryObject<GeoSetArmorItem>> RUSTSILK = new ArrayList<>();
    public static final List<RegistryObject<GeoSetArmorItem>> ALL = new ArrayList<>();
    private static final SuitMaterial DIVING_MATERIAL = new SuitMaterial(
            Map.of(Part.HELMET, 6), 7, com.hp.thermalshockreforged.backport.BackportSounds.SILENT,
            () -> Ingredient.of(MaterialContent.items().get("corrial_ingot").get()),
            new ResourceLocation(ThermalShockReforged.MOD_ID, "corrial_diving_helmet"), 1, .2F);
    private static final SuitMaterial DEV_SCARF_MATERIAL = new SuitMaterial(
            Map.of(Part.CHESTPLATE, 4), 50, SoundEvents.SNOW_PLACE,
            () -> Ingredient.EMPTY,
            new ResourceLocation(ThermalShockReforged.MOD_ID, "dev_scarf"), 0, .1F);
    private static final SuitMaterial STRANGESILK_MATERIAL = new SuitMaterial(
            Map.of(Part.HELMET, 3, Part.CHESTPLATE, 3), 9, SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> Ingredient.of(RUSTSILK.get(0).get(), RUSTSILK.get(1).get()),
            new ResourceLocation(ThermalShockReforged.MOD_ID, "strangesilk_armour"), 0, 0);
    public static final RegistryObject<GeoSetArmorItem> CORRIAL_DIVING_HELMET = ITEMS.register("corrial_diving_helmet_helmet", () -> new GeoSetArmorItem(DIVING_MATERIAL, Part.HELMET, GeoSetArmorItem.Style.CORRIAL_DIVING, new Item.Properties().durability(330)));
    public static final RegistryObject<GeoSetArmorItem> DEV_SCARF = ITEMS.register("dev_scarf_chestplate", () -> new GeoSetArmorItem(DEV_SCARF_MATERIAL, Part.CHESTPLATE, GeoSetArmorItem.Style.DEV_SCARF, new Item.Properties().durability(368).fireResistant()));
    public static final RegistryObject<GeoSetArmorItem> STRANGESILK_HELMET = ITEMS.register("strangesilk_armour_helmet", () -> new GeoSetArmorItem(STRANGESILK_MATERIAL, Part.HELMET, GeoSetArmorItem.Style.STRANGESILK, new Item.Properties().durability(165)));
    public static final RegistryObject<GeoSetArmorItem> STRANGESILK_CHESTPLATE = ITEMS.register("strangesilk_armour_chestplate", () -> new GeoSetArmorItem(STRANGESILK_MATERIAL, Part.CHESTPLATE, GeoSetArmorItem.Style.STRANGESILK, new Item.Properties().durability(240)));
    private static final SuitMaterial RUBY_MATERIAL = material(false);
    private static final SuitMaterial CARBORUNDUM_MATERIAL = material(true);
    private static final SuitMaterial GOOPACK_MATERIAL = new SuitMaterial(
            Map.of(Part.CHESTPLATE, 8), 12, SoundEvents.ARMOR_EQUIP_NETHERITE,
            () -> Ingredient.of(MaterialContent.items().get("stratus_alloy").get()),
            new ResourceLocation(ThermalShockReforged.MOD_ID, "goopack"), 2, .2F);
    public static final RegistryObject<GeoSetArmorItem> SCOUT_HELMET = ITEMS.register("carborundum_scout_helmet_helmet", () ->
            new GeoSetArmorItem(CARBORUNDUM_MATERIAL, Part.HELMET, GeoSetArmorItem.Style.SCOUT, new Item.Properties().durability(Part.HELMET.getDurability(35))));
    public static final RegistryObject<GeoSetArmorItem> GOOPACK = ITEMS.register("goopack_chestplate", () ->
            new GeoSetArmorItem(GOOPACK_MATERIAL, Part.CHESTPLATE, GeoSetArmorItem.Style.GOOPACK, new Item.Properties().durability(Part.CHESTPLATE.getDurability(35))));
    private static final SuitMaterial RUBY_ZENITH_MATERIAL = zenithMaterial(false, "ruby_zenith_armor");
    private static final SuitMaterial BLOOD_ZENITH_MATERIAL = zenithMaterial(true, "blood_zenith_armor");
    private static final SuitMaterial BLOOD_MATERIAL = zenithMaterial(true, "blood_armor");
    private static final SuitMaterial RUSTSILK_MATERIAL = new SuitMaterial(
            Map.of(Part.HELMET, 1, Part.CHESTPLATE, 1), 9, SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> Ingredient.EMPTY, new ResourceLocation(ThermalShockReforged.MOD_ID, "rustsilk_armour"), 0, 0);
    private static final SuitMaterial SENTRY_MATERIAL = new SuitMaterial(
            Map.of(Part.HELMET, 7, Part.CHESTPLATE, 7), 50, SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> Ingredient.of(MaterialContent.items().get("silver_sentrapede_hide").get()),
            new ResourceLocation(ThermalShockReforged.MOD_ID, "sentry"), 0, 0);

    static {
        ALL.addAll(List.of(SCOUT_HELMET, GOOPACK, CORRIAL_DIVING_HELMET, DEV_SCARF, STRANGESILK_HELMET, STRANGESILK_CHESTPLATE));
        RUSTSILK.add(ITEMS.register("rustsilk_armour_helmet", () -> new GeoSetArmorItem(RUSTSILK_MATERIAL, Part.HELMET, GeoSetArmorItem.Style.RUSTSILK, new Item.Properties().durability(55))));
        RUSTSILK.add(ITEMS.register("rustsilk_armour_chestplate", () -> new GeoSetArmorItem(RUSTSILK_MATERIAL, Part.CHESTPLATE, GeoSetArmorItem.Style.RUSTSILK, new Item.Properties().durability(80))));
        ALL.addAll(RUSTSILK);
        for (Part type : List.of(Part.HELMET, Part.CHESTPLATE, Part.LEGGINGS, Part.BOOTS)) {
            RUBY.add(ITEMS.register("ruby_armor_" + type.getName(), () -> new GeoSetArmorItem(RUBY_MATERIAL, type, false, new Item.Properties().durability(type.getDurability(35)))));
            CARBORUNDUM.add(ITEMS.register("carborundum_armor_" + type.getName(), () -> new GeoSetArmorItem(CARBORUNDUM_MATERIAL, type, true, new Item.Properties().durability(type.getDurability(35)))));
            RUBY_ZENITH.add(ITEMS.register("ruby_zenith_armor_" + type.getName(), () -> new GeoSetArmorItem(RUBY_ZENITH_MATERIAL, type, GeoSetArmorItem.Style.RUBY_ZENITH, new Item.Properties().durability(type.getDurability(50)))));
            BLOOD_ZENITH.add(ITEMS.register("blood_zenith_armor_" + type.getName(), () -> new GeoSetArmorItem(BLOOD_ZENITH_MATERIAL, type, GeoSetArmorItem.Style.BLOOD_ZENITH, new Item.Properties().durability(type.getDurability(50)))));
            BLOOD.add(ITEMS.register("blood_armor_" + type.getName(), () -> new GeoSetArmorItem(BLOOD_MATERIAL, type, GeoSetArmorItem.Style.BLOOD, new Item.Properties().durability(type.getDurability(32)))));
        }
        ALL.addAll(RUBY);
        ALL.addAll(CARBORUNDUM);
        ALL.addAll(RUBY_ZENITH);
        ALL.addAll(BLOOD_ZENITH);
        ALL.addAll(BLOOD);
        for (Part type : List.of(Part.HELMET, Part.CHESTPLATE)) {
            SENTRY.add(ITEMS.register("sentry_" + type.getName(), () -> new GeoSetArmorItem(SENTRY_MATERIAL, type,
                    GeoSetArmorItem.Style.SENTRY, new Item.Properties().durability(type.getDurability(23)))));
        }
        ALL.addAll(SENTRY);
    }

    private static SuitMaterial material(boolean carbon) {
        return new SuitMaterial(Map.of(Part.HELMET, carbon ? 5 : 4, Part.CHESTPLATE, carbon ? 8 : 7,
                Part.LEGGINGS, carbon ? 5 : 4, Part.BOOTS, carbon ? 4 : 3), carbon ? 12 : 9,
                carbon ? SoundEvents.ARMOR_EQUIP_NETHERITE : SoundEvents.ARMOR_EQUIP_DIAMOND,
                () -> Ingredient.of(MaterialContent.items().get(carbon ? "carborundum" : "ruby").get()),
                new ResourceLocation(ThermalShockReforged.MOD_ID, carbon ? "carborundum_armor" : "ruby_armor"),
                carbon ? 2 : 1, carbon ? 0.2F : 0);
    }

    private static SuitMaterial zenithMaterial(boolean blood, String layer) {
        return new SuitMaterial(Map.of(Part.HELMET, blood ? 5 : 4, Part.CHESTPLATE, blood ? 8 : 7,
                Part.LEGGINGS, blood ? 3 : 4, Part.BOOTS, 3), blood ? 6 : 9, SoundEvents.ARMOR_EQUIP_DIAMOND,
                () -> Ingredient.of(MaterialContent.items().get(blood ? "bloodstone" : "ruby").get()),
                new ResourceLocation(ThermalShockReforged.MOD_ID, layer),
                blood ? 2.5F : 1.0F, blood ? 0.1F : 0.0F);
    }

    public static void register(IEventBus bus) {
        PARTICLES.register(bus);
        ITEMS.register(bus);
        MinecraftForge.EVENT_BUS.addListener(ArmorSetEvents::tick);
        MinecraftForge.EVENT_BUS.addListener(ArmorSetEvents::death);
        MinecraftForge.EVENT_BUS.addListener(ArmorSetEvents::clonePlayer);
        MinecraftForge.EVENT_BUS.addListener(ArmorSetEvents::serverTick);
        MinecraftForge.EVENT_BUS.addListener(ArmorSetEvents::fall);
        MinecraftForge.EVENT_BUS.addListener(SpecialArmorEvents::hurt);
    }
}

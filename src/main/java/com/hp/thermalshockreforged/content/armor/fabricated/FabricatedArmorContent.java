package com.hp.thermalshockreforged.content.armor.fabricated;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialContent;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ArmorItem;
import com.hp.thermalshockreforged.content.armor.SuitMaterial;
import com.hp.thermalshockreforged.content.armor.SuitMaterial.Part;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class FabricatedArmorContent {
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registry.MOB_EFFECT_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<MobEffect> COOLDOWN_VISUAL = EFFECTS.register("propulsion_boots_cooldown", CooldownVisual::new);
    private static final SuitMaterial PROPULSION_MATERIAL = new SuitMaterial(
            Map.of(Part.BOOTS, 3), 9, SoundEvents.ARMOR_EQUIP_IRON,
            () -> Ingredient.of(MaterialContent.items().get("corrial_ingot").get()),
            id("propulsion_boots"), 1, 0);
    private static final SuitMaterial SILENCED_MATERIAL = new SuitMaterial(
            Map.of(Part.HELMET, 7, Part.CHESTPLATE, 5), 20, SoundEvents.ARMOR_EQUIP_NETHERITE,
            () -> Ingredient.of(MaterialContent.items().get("stratus_alloy").get()),
            id("silenced_armor"), 2, .1F);
    public static final RegistryObject<FabricatedArmorItem> PROPULSION_BOOTS = ITEMS.register("propulsion_boots_boots", () -> new FabricatedArmorItem(
            PROPULSION_MATERIAL, Part.BOOTS, FabricatedArmorItem.Style.PROPULSION, new Item.Properties().durability(234)));
    public static final RegistryObject<FabricatedArmorItem> SILENCED_HELMET = ITEMS.register("silenced_armor_helmet", () -> new FabricatedArmorItem(
            SILENCED_MATERIAL, Part.HELMET, FabricatedArmorItem.Style.SILENCED, new Item.Properties().durability(572).fireResistant()));
    public static final RegistryObject<FabricatedArmorItem> SILENCED_CHESTPLATE = ITEMS.register("silenced_armor_chestplate", () -> new FabricatedArmorItem(
            SILENCED_MATERIAL, Part.CHESTPLATE, FabricatedArmorItem.Style.SILENCED, new Item.Properties().durability(832).fireResistant()));
    public static final List<RegistryObject<FabricatedArmorItem>> ALL = List.of(PROPULSION_BOOTS, SILENCED_HELMET, SILENCED_CHESTPLATE);

    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        EFFECTS.register(bus);
        bus.addListener(FabricatedArmorPayloads::register);
        MinecraftForge.EVENT_BUS.addListener(FabricatedArmorEvents::tick);
        MinecraftForge.EVENT_BUS.addListener(FabricatedArmorEvents::death);
        MinecraftForge.EVENT_BUS.addListener(FabricatedArmorEvents::clonePlayer);
        MinecraftForge.EVENT_BUS.addListener(FabricatedArmorEvents::tracking);
        MinecraftForge.EVENT_BUS.addListener(FabricatedArmorEvents::login);
        MinecraftForge.EVENT_BUS.addListener(FabricatedArmorEvents::dimension);
    }

    private static final class CooldownVisual extends MobEffect {
        private CooldownVisual() { super(MobEffectCategory.NEUTRAL, 0x999999); }
        @Override public java.util.List<net.minecraft.world.item.ItemStack> getCurativeItems() { return new java.util.ArrayList<>(); }
    }
}

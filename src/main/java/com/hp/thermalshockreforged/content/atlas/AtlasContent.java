package com.hp.thermalshockreforged.content.atlas;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.*;

public final class AtlasContent {
    public static final ResourceKey<Level> PALACE = ResourceKey.create(Registry.DIMENSION_REGISTRY, new ResourceLocation(ThermalShockReforged.MOD_ID, "aqeron"));
    public static final ResourceLocation BASE_TEMPLATE = new ResourceLocation(ThermalShockReforged.MOD_ID, "atlasbase");
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Item> VIRUSTONE = ITEMS.register("virustone", VirustoneItem::new);
    public static final RegistryObject<Item> SHATTERSTONE = ITEMS.register("shatterstone", KeystoneItem::new);
    public static final RegistryObject<Item> KEYSTONE = ITEMS.register("keystone", KeystoneItem::new);
    public static final RegistryObject<MenuType<AtlasMenu>> MENU = MENUS.register("atlas_menu", () -> IForgeMenuType.create(AtlasMenu::new));
    public static final RegistryObject<EntityType<AtlasActivationEntity>> ACTIVATION = ENTITIES.register("atlas_activation", () -> EntityType.Builder.of(AtlasActivationEntity::new, MobCategory.MISC).noSummon().fireImmune().sized(0.01F, 0.01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":atlas_activation"));
    private AtlasContent() { }
    public static void register(IEventBus bus) { ITEMS.register(bus); MENUS.register(bus); ENTITIES.register(bus); }
}

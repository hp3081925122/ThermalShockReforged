package com.hp.thermalshockreforged.entity.benzor;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.npc.benzor.BenzorMenus;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class BenzorContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<BenzorEntity>> BENZOR = TYPES.register("benzor", () -> EntityType.Builder.of(BenzorEntity::new, MobCategory.MONSTER).sized(3, 3.3F).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("benzor").toString()));
    static { ITEMS.register("benzor_spawn_egg", () -> new ForgeSpawnEggItem(BENZOR, -1, -1, new Item.Properties())); }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); BenzorMenus.register(bus); bus.addListener(BenzorContent::attributes); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(BENZOR.get(), BenzorEntity.createAttributes().build()); }
    private BenzorContent() { }
}

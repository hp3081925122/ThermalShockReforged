package com.hp.thermalshockreforged.entity.gardenling;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class GardenlingContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<GardenlingEntity>> GARDENLING = TYPES.register("gardenling", () ->
            EntityType.Builder.of(GardenlingEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F).clientTrackingRange(16).updateInterval(3).build("thermal_shock_reforged:gardenling"));
    public static final RegistryObject<Block> CONSTRUCTOR = BLOCKS.register("gardenling_constructor", GardenlingConstructorBlock::new);

    static { ITEMS.register(CONSTRUCTOR.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(CONSTRUCTOR.get(), new net.minecraft.world.item.Item.Properties())); }

    private GardenlingContent() { }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener(GardenlingContent::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) { event.put(GARDENLING.get(), GardenlingEntity.createAttributes().build()); }
}

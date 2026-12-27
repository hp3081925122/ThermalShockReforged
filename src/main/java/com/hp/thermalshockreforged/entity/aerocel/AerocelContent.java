package com.hp.thermalshockreforged.entity.aerocel;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class AerocelContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<AerocelEntity>> AEROCEL = TYPES.register("aerocel", () -> EntityType.Builder.of(AerocelEntity::new, MobCategory.AMBIENT).sized(4.6F, 4F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":aerocel"));
    static { ITEMS.register("aerocel_spawn_egg", () -> new ForgeSpawnEggItem(AEROCEL, -1, -1, new Item.Properties())); }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(AerocelContent::attributes); bus.addListener(AerocelContent::placements); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(AEROCEL.get(), AerocelEntity.attributes().build()); }
    private static void placements(SpawnPlacementRegisterEvent event) { event.register(AEROCEL.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> pos.getY() >= 90, SpawnPlacementRegisterEvent.Operation.REPLACE); }
    private AerocelContent() { }
}

package com.hp.thermalshockreforged.entity.sentrarius;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.terrain.TerrainContent;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class SentrariusContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<SentrariusEntity>> SENTRARIUS = TYPES.register("sentrarius", () -> EntityType.Builder.of(SentrariusEntity::new, MobCategory.AMBIENT).sized(.8F, 2.4F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("sentrarius").toString()));
    static { ITEMS.register("sentrarius_spawn_egg", () -> new ForgeSpawnEggItem(SENTRARIUS, -1, -1, new Item.Properties())); }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(SentrariusContent::attributes); bus.addListener(SentrariusContent::placements); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(SENTRARIUS.get(), SentrariusEntity.createAttributes().build()); }
    private static void placements(SpawnPlacementRegisterEvent event) { event.register(SENTRARIUS.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> level.getBlockState(pos.below()).is(TerrainContent.SNOWY_SHALE.get()) || level.getBlockState(pos.below()).is(TerrainContent.GRASSY_SHALE.get()), SpawnPlacementRegisterEvent.Operation.REPLACE); }
    private SentrariusContent() { }
}

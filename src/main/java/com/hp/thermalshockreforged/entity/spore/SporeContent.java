package com.hp.thermalshockreforged.entity.spore;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.spore.block.*;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class SporeContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<BlightedSporeEntity>> BLIGHTED_SPORE = TYPES.register("blighted_spore", () -> EntityType.Builder.of(BlightedSporeEntity::new, MobCategory.AMBIENT).fireImmune().sized(0.6F, 0.6F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:blighted_spore"));
    public static final RegistryObject<SporePodBlock> SPORE_POD = BLOCKS.register("spore_pod", SporePodBlock::new);
    public static final RegistryObject<BlockEntityType<SporePodBlockEntity>> SPORE_POD_ENTITY = BLOCK_ENTITIES.register("spore_pod", () -> BlockEntityType.Builder.of(SporePodBlockEntity::new, SPORE_POD.get()).build(null));
    public static final RegistryObject<SporePodItem> SPORE_POD_ITEM = ITEMS.register("spore_pod", () -> new SporePodItem(SPORE_POD.get(), new Item.Properties()));
    static { ITEMS.register("blighted_spore_spawn_egg", () -> new ForgeSpawnEggItem(BLIGHTED_SPORE, -1, -1, new Item.Properties())); }
    private SporeContent() { }
    public static void register(IEventBus bus) {
        TYPES.register(bus); ITEMS.register(bus); BLOCKS.register(bus); BLOCK_ENTITIES.register(bus);
        bus.addListener(SporeContent::attributes); bus.addListener(SporeContent::placements);
    }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(BLIGHTED_SPORE.get(), BlightedSporeEntity.createAttributes().build()); }
    private static void placements(SpawnPlacementRegisterEvent event) { event.register(BLIGHTED_SPORE.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE); }

}

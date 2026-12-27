package com.hp.thermalshockreforged.entity.ecosystem;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.ecosystem.block.*;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class EcosystemContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<ChillooEntity>> CHILLOO = TYPES.register("chilloo", () -> EntityType.Builder.of(ChillooEntity::new, MobCategory.AMBIENT).sized(1.2F, 1.3F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:chilloo"));
    public static final RegistryObject<EntityType<SpringlingEntity>> SPRINGLING = TYPES.register("springling", () -> EntityType.Builder.of(SpringlingEntity::new, MobCategory.AMBIENT).sized(0.9F, 0.9F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:springling"));
    public static final RegistryObject<EntityType<RaincatcherEntity>> RAINCATCHER = TYPES.register("raincatcher", () -> EntityType.Builder.of(RaincatcherEntity::new, MobCategory.MONSTER).sized(0.6F, 1.7F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:raincatcher"));
    public static final RegistryObject<ChillooEggBlock> CHILLOO_EGG = BLOCKS.register("chilloo_egg", ChillooEggBlock::new);
    public static final RegistryObject<BlockEntityType<ChillooEggBlockEntity>> CHILLOO_EGG_ENTITY = BLOCK_ENTITIES.register("chilloo_egg", () -> BlockEntityType.Builder.of(ChillooEggBlockEntity::new, CHILLOO_EGG.get()).build(null));

    static {
        ITEMS.register(CHILLOO_EGG.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(CHILLOO_EGG.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register("chilloo_spawn_egg", () -> new ForgeSpawnEggItem(CHILLOO, -1, -1, new Item.Properties()));
        ITEMS.register("springling_spawn_egg", () -> new ForgeSpawnEggItem(SPRINGLING, -1, -1, new Item.Properties()));
        ITEMS.register("raincatcher_spawn_egg", () -> new ForgeSpawnEggItem(RAINCATCHER, -1, -1, new Item.Properties()));
    }

    private EcosystemContent() { }

    static boolean hasType(LivingEntity entity, String path) { return Registry.ENTITY_TYPE.getKey(entity.getType()).equals(new ResourceLocation(ThermalShockReforged.MOD_ID, path)); }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        ITEMS.register(bus);
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
        bus.addListener(EcosystemContent::attributes);
        bus.addListener(EcosystemContent::placements);

    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(CHILLOO.get(), ChillooEntity.createAttributes().build());
        event.put(SPRINGLING.get(), SpringlingEntity.createAttributes().build());
        event.put(RAINCATCHER.get(), RaincatcherEntity.createAttributes().build());
    }



    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(CHILLOO.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(SPRINGLING.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> {
            var id = Registry.BLOCK.getKey(level.getBlockState(pos.below()).getBlock());
            return id.getNamespace().equals(ThermalShockReforged.MOD_ID) && id.getPath().equals("shale");
        }, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(RAINCATCHER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> {
            var id = Registry.BLOCK.getKey(level.getBlockState(pos.below()).getBlock());
            return (level.getLevelData().isThundering() || level.getLevelData().isRaining()) && id.getNamespace().equals(ThermalShockReforged.MOD_ID)
                    && (id.getPath().equals("snowy_shale") || id.getPath().equals("snowy_cobalt"));
        }, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}

package com.hp.thermalshockreforged.content.farming;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.Registry;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class FarmingContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final Map<CropKind, RegistryObject<Block>> CROPS = new EnumMap<>(CropKind.class);
    private static final Map<CropKind, RegistryObject<FarmSeedBlock>> SEEDS = new EnumMap<>(CropKind.class);
    private static final Map<CropKind, RegistryObject<GeoCropItem>> GEO_ITEMS = new EnumMap<>(CropKind.class);
    private static final Map<CropKind, RegistryObject<BlockEntityType<SeedBlockEntity>>> SEED_ENTITIES = new EnumMap<>(CropKind.class);
    private static final Map<CropKind, RegistryObject<BlockEntityType<GeoCropBlockEntity>>> CROP_ENTITIES = new EnumMap<>(CropKind.class);
    public static final RegistryObject<PlanterBlock> PLANTER_POT = BLOCKS.register("planter_pot", () -> new PlanterBlock(true));
    public static final RegistryObject<PlanterBlock> PLANTER_BOX = BLOCKS.register("planter_box", () -> new PlanterBlock(false));
    public static final RegistryObject<BarbubbleMelonItem> BARBUBBLE_MELON = ITEMS.register("barbubble_melon", BarbubbleMelonItem::new);
    public static final RegistryObject<SimpleParticleType> HEARTHFLY = PARTICLES.register("hearthfly", () -> new SimpleParticleType(false));

    static {
        ITEMS.register(PLANTER_POT.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(PLANTER_POT.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(PLANTER_BOX.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(PLANTER_BOX.get(), new net.minecraft.world.item.Item.Properties()));
        for (CropKind kind : CropKind.values()) {
            RegistryObject<Block> crop = BLOCKS.register(kind.id, () -> kind == CropKind.SKORIO ? new SkorioBlock() : kind == CropKind.BARBUBBLE ? new BarbubbleBlock() : kind == CropKind.FROST_LOTUS ? new GeoCropBlock(kind) : new GeoCropBlock.Directional(kind));
            CROPS.put(kind, crop);
            if (kind.geo) GEO_ITEMS.put(kind, ITEMS.register(kind.id, () -> new GeoCropItem(crop.get(), kind)));
            else ITEMS.register(crop.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(crop.get(), new net.minecraft.world.item.Item.Properties()));
            var seed = BLOCKS.register(kind.id + "_seed", () -> new FarmSeedBlock(kind));
            SEEDS.put(kind, seed);
            ITEMS.register(seed.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(seed.get(), new net.minecraft.world.item.Item.Properties()));
            SEED_ENTITIES.put(kind, ENTITIES.register(kind.id + "_seed", () -> BlockEntityType.Builder.of((pos, state) -> new SeedBlockEntity(kind, pos, state), seed.get()).build(null)));
            if (kind.geo) CROP_ENTITIES.put(kind, ENTITIES.register(kind.id, () -> BlockEntityType.Builder.of((pos, state) -> new GeoCropBlockEntity(kind, pos, state), crop.get()).build(null)));
        }
    }

    public static Block crop(CropKind kind) { return CROPS.get(kind).get(); }
    public static FarmSeedBlock seed(CropKind kind) { return SEEDS.get(kind).get(); }
    public static BlockEntityType<SeedBlockEntity> seedEntity(CropKind kind) { return SEED_ENTITIES.get(kind).get(); }
    public static BlockEntityType<GeoCropBlockEntity> cropEntity(CropKind kind) { return CROP_ENTITIES.get(kind).get(); }
    public static GeoCropItem geoItem(CropKind kind) { return GEO_ITEMS.get(kind).get(); }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        PARTICLES.register(bus);

    }

}

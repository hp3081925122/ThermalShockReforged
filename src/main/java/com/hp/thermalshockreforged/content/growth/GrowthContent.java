package com.hp.thermalshockreforged.content.growth;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.terrain.ThermalSaplingBlock;
import com.hp.thermalshockreforged.entity.growth.GrowthEntities;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class GrowthContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final Map<String, RegistryObject<Block>> BLOCK_VALUES = new LinkedHashMap<>();
    private static final Map<String, RegistryObject<BlockEntityType<GrowthInventoryBlockEntity>>> INVENTORIES = new LinkedHashMap<>();
    public static final RegistryObject<Block> STARFRUIT = block("starfruit", () -> new HangingFruitBlock(false));
    public static final RegistryObject<Block> LUNALEMON = block("lunalemon", () -> new HangingFruitBlock(true));
    public static final RegistryObject<Block> STARFRUIT_SEED = block("starfruit_seed", () -> new ThermalSaplingBlock("starfruit", "starfruit_tree"));
    public static final RegistryObject<Block> LUNALEMON_SEED = block("lunalemon_seed", () -> new ThermalSaplingBlock("lunalemon", "lunalemon_tree"));
    public static final RegistryObject<Block> FUSCIUM = block("fuscium", TallStemBlock.Waterlogged::new);
    public static final RegistryObject<Block> CERULEUM = block("ceruleum", TallStemBlock.Waterlogged::new);
    public static final RegistryObject<Block> VERDIUM = block("verdium", TallStemBlock.Waterlogged::new);
    public static final RegistryObject<Block> SPIRE_BLOSSOM_STEM = block("spire_blossom_stem", TallStemBlock::new);
    public static final RegistryObject<Block> SPIRE_BLOOM_RUBICON = block("spire_bloom_rubicon", SpireTipBlock::new);
    public static final RegistryObject<Block> SPARKLER_STEM = block("vermillion_sparkler_stem", () -> new SparklerBlock(0));
    public static final RegistryObject<Block> SPARKLER_TOP_1 = block("vermillion_sparkler_top_1", () -> new SparklerBlock(3));
    public static final RegistryObject<Block> SPARKLER_TOP_2 = block("vermillion_sparkler_top_2", () -> new SparklerBlock(5));
    public static final RegistryObject<Block> SPARKLER_TOP_3 = block("vermillion_sparkler_top_3", () -> new SparklerBlock(10));
    public static final RegistryObject<Block> GEL_BULB = BLOCKS.register("gel_bulb", GelBulbBlock::new);
    public static final RegistryObject<GelBulbItem> GEL_BULB_ITEM = ITEMS.register("gel_bulb", () -> new GelBulbItem(GEL_BULB.get()));
    public static final RegistryObject<Block> VISI_BULB = block("visi_bulb", VisiBulbBlock::new);
    public static final RegistryObject<Block> GELSHOOTER_SEED = block("gelshooter_seed", GelshooterSeedBlock::new);
    public static final RegistryObject<BlockEntityType<GelBulbBlockEntity>> GEL_ENTITY = ENTITIES.register("gel_bulb", () -> BlockEntityType.Builder.of(GelBulbBlockEntity::new, GEL_BULB.get()).build(null));
    static {
        for (GrowthKind kind : GrowthKind.values()) block(kind.id + "_seed", () -> new GrowthSeedBlock(kind));
        for (String id : List.of("sparkler_seed", "gel_bulb_seed", "visi_bulb_seed", "visi_bulb")) INVENTORIES.put(id,
                ENTITIES.register(id, () -> BlockEntityType.Builder.of(GrowthInventoryBlockEntity::new, BLOCK_VALUES.get(id).get()).build(null)));
    }
    private static RegistryObject<Block> block(String id, Supplier<Block> factory) {
        RegistryObject<Block> holder = BLOCKS.register(id, factory);
        BLOCK_VALUES.put(id, holder);
        ITEMS.register(holder.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(holder.get(), new net.minecraft.world.item.Item.Properties()));
        return holder;
    }
    public static Block block(String id) { return id.equals("gel_bulb") ? GEL_BULB.get() : BLOCK_VALUES.get(id).get(); }
    public static BlockEntityType<GrowthInventoryBlockEntity> inventoryType(Block block) { return INVENTORIES.get(Registry.BLOCK.getKey(block).getPath()).get(); }
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);

        GrowthEntities.register(bus);
    }

}

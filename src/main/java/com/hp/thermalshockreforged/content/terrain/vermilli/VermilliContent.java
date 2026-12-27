package com.hp.thermalshockreforged.content.terrain.vermilli;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.terrain.SnowCoveredLeaves;
import com.hp.thermalshockreforged.content.terrain.ThermalSaplingBlock;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class VermilliContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registry.FEATURE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Block> VERMILLI_LEAVES = BLOCKS.register("vermilli_leaves", () -> new SnowCoveredLeaves(MaterialColor.COLOR_RED, 8, false));
    public static final RegistryObject<Block> VERMILLION_SAPLING = BLOCKS.register("vermillion_sapling", () -> new ThermalSaplingBlock("vermillion", "vermillion_tree"));
    public static final RegistryObject<StructureFeature> STRUCTURE_FEATURE = FEATURES.register("structure_feature", StructureFeature::new);

    static {
        ITEMS.register(VERMILLI_LEAVES.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(VERMILLI_LEAVES.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(VERMILLION_SAPLING.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(VERMILLION_SAPLING.get(), new net.minecraft.world.item.Item.Properties()));
    }

    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); FEATURES.register(bus); }
}

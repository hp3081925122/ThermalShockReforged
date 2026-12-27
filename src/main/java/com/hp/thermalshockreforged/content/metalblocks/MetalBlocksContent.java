package com.hp.thermalshockreforged.content.metalblocks;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class MetalBlocksContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<MetalStorageBlock> STRATOSILVER = BLOCKS.register("stratosilver_block", () -> new MetalStorageBlock(MaterialColor.GOLD));
    public static final RegistryObject<MetalStorageBlock> STRATUS_ALLOY = BLOCKS.register("stratus_alloy_block", () -> new MetalStorageBlock(MaterialColor.COLOR_LIGHT_BLUE));
    static {
        ITEMS.register(STRATOSILVER.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(STRATOSILVER.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(STRATUS_ALLOY.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(STRATUS_ALLOY.get(), new net.minecraft.world.item.Item.Properties()));
    }
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}

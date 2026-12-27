package com.hp.thermalshockreforged.content.displayutility;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class DisplayUtilityContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Block> REINFORCED_WINDOW = BLOCKS.register("reinforced_window", ReinforcedWindowBlock::new);
    public static final RegistryObject<Block> TRIDENT_LAMP = BLOCKS.register("trident_lamp", TridentLampBlock::new);

    static {
        ITEMS.register(REINFORCED_WINDOW.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(REINFORCED_WINDOW.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(TRIDENT_LAMP.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(TRIDENT_LAMP.get(), new net.minecraft.world.item.Item.Properties()));
    }

    private DisplayUtilityContent() { }
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); }
}

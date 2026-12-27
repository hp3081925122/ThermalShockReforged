package com.hp.thermalshockreforged.content.gemlocks;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import java.util.Map;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class GemlocksContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final Map<GemlockKind, RegistryObject<GemlockBlock>> VALUES = new EnumMap<>(GemlockKind.class);
    static {
        for (var kind : GemlockKind.values()) {
            var block = BLOCKS.register(kind.id, () -> new GemlockBlock(kind));
            VALUES.put(kind, block);
            ITEMS.register(block.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(block.get(), new net.minecraft.world.item.Item.Properties()));
        }
    }
    private GemlocksContent() { }
    public static GemlockBlock block(GemlockKind kind) { return VALUES.get(kind).get(); }
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); }
}

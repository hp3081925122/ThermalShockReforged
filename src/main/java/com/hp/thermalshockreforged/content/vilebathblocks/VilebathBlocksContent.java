package com.hp.thermalshockreforged.content.vilebathblocks;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class VilebathBlocksContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Block> THERMAL_GEYSER = BLOCKS.register("thermal_geyser", ThermalGeyserBlock::new);
    public static final RegistryObject<Block> HANGING_SPARKLER_BULB = BLOCKS.register("hanging_sparkler_bulb", HangingSparklerBulbBlock::new);
    public static final RegistryObject<Block> SPARKLER_BULB = BLOCKS.register("sparkler_bulb", HangingSparklerBulbBlock::new);
    public static final RegistryObject<Block> FOG_MACHINE = BLOCKS.register("fog_machine", FogMachineBlock::new);
    public static final RegistryObject<BlockEntityType<ThermalGeyserBlockEntity>> THERMAL_GEYSER_ENTITY = TYPES.register("thermal_geyser", () -> BlockEntityType.Builder.of(ThermalGeyserBlockEntity::new, THERMAL_GEYSER.get()).build(null));
    static { ITEMS.register(THERMAL_GEYSER.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(THERMAL_GEYSER.get(), new net.minecraft.world.item.Item.Properties())); ITEMS.register(HANGING_SPARKLER_BULB.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(HANGING_SPARKLER_BULB.get(), new net.minecraft.world.item.Item.Properties())); ITEMS.register(SPARKLER_BULB.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(SPARKLER_BULB.get(), new net.minecraft.world.item.Item.Properties())); ITEMS.register(FOG_MACHINE.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(FOG_MACHINE.get(), new net.minecraft.world.item.Item.Properties())); }
    public static void register(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); TYPES.register(bus);  }

    private VilebathBlocksContent() { }
}

package com.hp.thermalshockreforged.content.lights;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class LightsContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<GlowstickBlock> GLOWSTICK = BLOCKS.register("glowstick", GlowstickBlock::new);
    public static final RegistryObject<GlowstickItem> GLOWSTICK_ITEM = ITEMS.register("glowstick", () -> new GlowstickItem(GLOWSTICK.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<GlowstickBlockEntity>> GLOWSTICK_ENTITY = ENTITIES.register("glowstick", () -> BlockEntityType.Builder.of(GlowstickBlockEntity::new, GLOWSTICK.get()).build(null));

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);

    }


}

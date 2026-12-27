package com.hp.thermalshockreforged.content.outcrops;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class OutcropContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registry.FEATURE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final Map<OutcropKind, RegistryObject<OutcropBlock>> BLOCK_VALUES = new EnumMap<>(OutcropKind.class);
    private static final Map<OutcropKind, RegistryObject<OutcropItem>> ITEM_VALUES = new EnumMap<>(OutcropKind.class);
    private static final Map<OutcropKind, RegistryObject<BlockEntityType<OutcropBlockEntity>>> ENTITY_VALUES = new EnumMap<>(OutcropKind.class);
    static {
        for (var kind : OutcropKind.values()) {
            var block = BLOCKS.register(kind.id, () -> new OutcropBlock(kind));
            BLOCK_VALUES.put(kind, block);
            ITEM_VALUES.put(kind, ITEMS.register(kind.id, () -> new OutcropItem(block.get(), kind)));
            ENTITY_VALUES.put(kind, ENTITIES.register(kind.id, () -> BlockEntityType.Builder.<OutcropBlockEntity>of((pos, state) -> new OutcropBlockEntity(kind, pos, state), block.get()).build(null)));
            FEATURES.register(kind.id + "_generation", () -> new OutcropFeature(kind.oreChoice));
        }
    }
    private OutcropContent() { }
    public static OutcropBlock block(OutcropKind kind) { return BLOCK_VALUES.get(kind).get(); }
    public static OutcropItem item(OutcropKind kind) { return ITEM_VALUES.get(kind).get(); }
    public static BlockEntityType<OutcropBlockEntity> entity(OutcropKind kind) { return ENTITY_VALUES.get(kind).get(); }
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        FEATURES.register(bus);

    }

}

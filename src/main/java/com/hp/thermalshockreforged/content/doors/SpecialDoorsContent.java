package com.hp.thermalshockreforged.content.doors;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class SpecialDoorsContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registry.BLOCK_ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final Map<DoorKind, RegistryObject<SpecialDoorBlock>> DOORS = new EnumMap<>(DoorKind.class);
    private static final Map<DoorKind, RegistryObject<SpecialDoorItem>> DISPLAY_ITEMS = new EnumMap<>(DoorKind.class);
    private static final Map<DoorKind, RegistryObject<BlockEntityType<SpecialDoorBlockEntity>>> TYPES = new EnumMap<>(DoorKind.class);
    private static final RegistryObject<MawDoorPartBlock> MAW_PART = BLOCKS.register("maw_door_part", MawDoorPartBlock::new);

    static {
        for (DoorKind kind : DoorKind.values()) {
            var block = BLOCKS.register(kind.id, () -> kind == DoorKind.BUNKER ? new SpecialDoorBlock.Bunker() : new SpecialDoorBlock(kind));
            DOORS.put(kind, block);
            DISPLAY_ITEMS.put(kind, ITEMS.register(kind.id, () -> new SpecialDoorItem(block.get(), kind)));
            TYPES.put(kind, ENTITIES.register(kind.id, () -> BlockEntityType.Builder.of((pos, state) -> new SpecialDoorBlockEntity(kind, pos, state), block.get()).build(null)));
        }
    }

    private SpecialDoorsContent() { }
    public static SpecialDoorBlock block(DoorKind kind) { return DOORS.get(kind).get(); }
    public static MawDoorPartBlock mawPart() { return MAW_PART.get(); }
    public static SpecialDoorItem item(DoorKind kind) { return DISPLAY_ITEMS.get(kind).get(); }
    public static BlockEntityType<SpecialDoorBlockEntity> entity(DoorKind kind) { return TYPES.get(kind).get(); }
    public static void register(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus);

    }

}

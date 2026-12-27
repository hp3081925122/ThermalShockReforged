package com.hp.thermalshockreforged.entity.jellercel;

import com.hp.thermalshockreforged.ThermalShockReforged;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class JellercelContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final Map<JellercelKind, RegistryObject<EntityType<JellercelEntity>>> VALUES = new EnumMap<>(JellercelKind.class);
    static {
        for (JellercelKind kind : JellercelKind.values()) {
            var type = TYPES.register(kind.id, () -> EntityType.Builder.<JellercelEntity>of((entityType, level) -> new JellercelEntity(entityType, level, kind), MobCategory.WATER_AMBIENT)
                    .sized(kind.width, kind.height).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":" + kind.id));
            VALUES.put(kind, type);
            ITEMS.register(kind.id + "_spawn_egg", () -> new ForgeSpawnEggItem(type, -1, -1, new Item.Properties()));
        }
    }
    private JellercelContent() { }
    public static EntityType<JellercelEntity> type(JellercelKind kind) { return VALUES.get(kind).get(); }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(JellercelContent::attributes); bus.addListener(JellercelContent::placements); }
    private static void attributes(EntityAttributeCreationEvent event) { for (JellercelKind kind : JellercelKind.values()) event.put(type(kind), kind.attributes().build()); }
    private static void placements(SpawnPlacementRegisterEvent event) {
        for (JellercelKind kind : JellercelKind.values()) event.register(type(kind), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getBlockState(pos).is(Blocks.WATER) && level.getBlockState(pos.above()).is(Blocks.WATER), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}

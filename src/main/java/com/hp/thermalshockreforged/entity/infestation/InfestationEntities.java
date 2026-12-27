package com.hp.thermalshockreforged.entity.infestation;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class InfestationEntities {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<InfestophageSeedEntity>> SEED = TYPES.register("infestophage_seed", () -> EntityType.Builder.of(InfestophageSeedEntity::new, MobCategory.AMBIENT).sized(0, 0).fireImmune().clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:infestophage_seed"));
    public static final RegistryObject<EntityType<InfestophageEntity>> INFESTOPHAGE = TYPES.register("infestophage", () -> EntityType.Builder.of(InfestophageEntity::new, MobCategory.MONSTER).sized(0.8F, 2).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:infestophage"));
    public static final RegistryObject<EntityType<LouseEntity>> LOUSE = TYPES.register("louse", () -> EntityType.Builder.of(LouseEntity::new, MobCategory.AMBIENT).sized(0.2F, 0.2F).clientTrackingRange(32).updateInterval(3).build("thermal_shock_reforged:louse"));

    static {
        ITEMS.register("infestophage_seed_spawn_egg", () -> new ForgeSpawnEggItem(SEED, -1, -1, new Item.Properties()));
        ITEMS.register("louse_spawn_egg", () -> new ForgeSpawnEggItem(LOUSE, -1, -1, new Item.Properties()));
    }

    private InfestationEntities() { }

    static boolean hasType(LivingEntity entity, String path) {
        return Registry.ENTITY_TYPE.getKey(entity.getType()).equals(new ResourceLocation(ThermalShockReforged.MOD_ID, path));
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        ITEMS.register(bus);
        bus.addListener(InfestationEntities::attributes);
        bus.addListener(InfestationEntities::placements);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SEED.get(), InfestophageSeedEntity.createAttributes().build());
        event.put(INFESTOPHAGE.get(), InfestophageEntity.createAttributes().build());
        event.put(LOUSE.get(), LouseEntity.createAttributes().build());
    }

    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(SEED.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> {
            var id = Registry.BLOCK.getKey(level.getBlockState(pos.below()).getBlock());
            return id.getNamespace().equals(ThermalShockReforged.MOD_ID)
                    && java.util.Set.of("snowy_shale", "grassy_shale", "snowy_cobalt", "snowy_sanctum_bricks").contains(id.getPath())
                    && level.canSeeSkyFromBelowWater(pos);
        }, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(LOUSE.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}

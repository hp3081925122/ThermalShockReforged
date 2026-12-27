package com.hp.thermalshockreforged.entity;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<SimpleParticleType> ZAP_PARTICLE = PARTICLES.register("zap_attack", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> TELEPORT_FLASH = PARTICLES.register("teleport_flash", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> ORB_RED_MED = PARTICLES.register("orb_red_med", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> ORB_RED_SMOL = PARTICLES.register("orb_red_smol", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> PROJECTILE_IMPACT = PARTICLES.register("projectile_impact", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> BLOOD_PETAL = PARTICLES.register("blood_petal", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> KILO_ATTACK = PARTICLES.register("kilo_attack", () -> new SimpleParticleType(true));
    public static final RegistryObject<EntityType<GalvaniteEntity>> GALVANITE = TYPES.register("galvanite", () -> EntityType.Builder.of(GalvaniteEntity::new, MobCategory.MONSTER).sized(0.6F, 2).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":galvanite"));
    public static final RegistryObject<EntityType<ForecastEntity>> FORECAST = TYPES.register("forecast", () -> EntityType.Builder.of(ForecastEntity::new, MobCategory.MONSTER).sized(0.8F, 1.2F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:forecast"));
    public static final RegistryObject<EntityType<ZapWarningEntity>> ZAP = TYPES.register("zap_attack_entity", () -> EntityType.Builder.of(ZapWarningEntity::new, MobCategory.MONSTER).sized(1.0F, 1.0F).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:zap_attack_entity"));

    public static final RegistryObject<EntityType<CrystalKoiEntity>> CRYSTAL_KOI = TYPES.register("crystal_koi", () -> EntityType.Builder.of(CrystalKoiEntity::new, MobCategory.WATER_AMBIENT).sized(0.3F, 0.3F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:crystal_koi"));

    public static final RegistryObject<EntityType<ScarletRayEntity>> SCARLET_RAY = TYPES.register("scarlet_ray", () -> EntityType.Builder.of(ScarletRayEntity::new, MobCategory.WATER_AMBIENT).sized(1.0F, 0.3F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:scarlet_ray"));

    public static final RegistryObject<EntityType<ProboskerEntity>> PROBOSKER = TYPES.register("probosker", () -> EntityType.Builder.of(ProboskerEntity::new, MobCategory.AMBIENT).sized(0.9F, 1.0F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:probosker"));

    public static final RegistryObject<EntityType<PondlerEntity>> PONDLER = TYPES.register("pondler", () -> EntityType.Builder.of(PondlerEntity::new, MobCategory.WATER_AMBIENT).sized(0.6F, 0.6F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:pondler"));

    static {
        ITEMS.register("pondler_spawn_egg", () -> new ForgeSpawnEggItem(PONDLER, -1, -1, new Item.Properties()));
        ITEMS.register("probosker_spawn_egg", () -> new ForgeSpawnEggItem(PROBOSKER, -1, -1, new Item.Properties()));
        ITEMS.register("scarlet_ray_spawn_egg", () -> new ForgeSpawnEggItem(SCARLET_RAY, -1, -1, new Item.Properties()));
        ITEMS.register("crystal_koi_spawn_egg", () -> new ForgeSpawnEggItem(CRYSTAL_KOI, -1, -1, new Item.Properties()));
        ITEMS.register("forecast_spawn_egg", () -> new ForgeSpawnEggItem(FORECAST, -1, -1, new Item.Properties()));
        ITEMS.register("galvanite_spawn_egg", () -> new ForgeSpawnEggItem(GALVANITE, -1, -1, new Item.Properties()));
    }

    private ModEntities() {
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        ITEMS.register(bus);
        PARTICLES.register(bus);
        bus.addListener(ModEntities::attributes);
        bus.addListener(ModEntities::spawnPlacements);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(ForecastEntity::join);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(ForecastEntity::attack);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(PONDLER.get(), PondlerEntity.createAttributes().build());
        event.put(PROBOSKER.get(), ProboskerEntity.createAttributes().build());
        event.put(SCARLET_RAY.get(), ScarletRayEntity.createAttributes().build());
        event.put(CRYSTAL_KOI.get(), CrystalKoiEntity.createAttributes().build());
        event.put(FORECAST.get(), ForecastEntity.createAttributes().build());
        event.put(ZAP.get(), ZapWarningEntity.createAttributes().build());
        event.put(GALVANITE.get(), GalvaniteEntity.createAttributes().build());
    }

    private static void spawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(GALVANITE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, position, random) -> {
            if (!level.getLevelData().isThundering() && !level.getLevelData().isRaining()) return false;
            var id = Registry.BLOCK.getKey(level.getBlockState(position.below()).getBlock());
            return id.getNamespace().equals(ThermalShockReforged.MOD_ID) && (id.getPath().equals("snowy_shale") || id.getPath().equals("snowy_cobalt"));
        }, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(PONDLER.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, position, random) -> level.getBlockState(position).is(net.minecraft.world.level.block.Blocks.WATER) && level.getBlockState(position.above()).is(net.minecraft.world.level.block.Blocks.WATER), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(PROBOSKER.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, position, random) -> {
            var id = Registry.BLOCK.getKey(level.getBlockState(position.below()).getBlock());
            return id.getNamespace().equals(ThermalShockReforged.MOD_ID) && (id.getPath().equals("grassy_shale") || id.getPath().equals("snowy_shale"))
                    && level.canSeeSkyFromBelowWater(position) && level.getLevel().isDay();
        }, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(CRYSTAL_KOI.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, position, random) -> level.getBlockState(position).is(net.minecraft.world.level.block.Blocks.WATER) && level.getBlockState(position.above()).is(net.minecraft.world.level.block.Blocks.WATER), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(SCARLET_RAY.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, position, random) -> level.getBlockState(position).is(net.minecraft.world.level.block.Blocks.WATER) && level.getBlockState(position.above()).is(net.minecraft.world.level.block.Blocks.WATER), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(FORECAST.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, position, random) -> {
            if (com.hp.thermalshockreforged.backport.SpawnHooks.isTrial(reason)) return true;
            if (!level.getLevelData().isThundering() && !level.getLevelData().isRaining()) return false;
            var id = Registry.BLOCK.getKey(level.getBlockState(position.below()).getBlock());
            return id.getNamespace().equals(ThermalShockReforged.MOD_ID) && (id.getPath().equals("snowy_shale") || id.getPath().equals("snowy_cobalt"));
        }, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}

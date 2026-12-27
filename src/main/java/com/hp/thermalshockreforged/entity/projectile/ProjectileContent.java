package com.hp.thermalshockreforged.entity.projectile;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ProjectileContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<MagneticBombEntity>> MAGNETIC_BOMB = TYPES.register("magnetic_bomb", () -> EntityType.Builder.<MagneticBombEntity>of(MagneticBombEntity::new, MobCategory.MONSTER).fireImmune().sized(.8F, .8F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:magnetic_bomb"));
    public static final RegistryObject<EntityType<MagneticBombEntity>> EPSILON_BOMB = TYPES.register("epsilon_bomb", () -> EntityType.Builder.<MagneticBombEntity>of(MagneticBombEntity::new, MobCategory.MONSTER).fireImmune().sized(1.5F, 1.5F).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:epsilon_bomb"));
    public static final RegistryObject<EntityType<MagneticDetonationEntity>> MAGNETIC_DETONATION = TYPES.register("magnetic_detonation_task", () -> EntityType.Builder.<MagneticDetonationEntity>of(MagneticDetonationEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build("thermal_shock_reforged:magnetic_detonation_task"));
    public static final RegistryObject<EntityType<VolcanoSparkEntity>> VOLCANO_SPARK_TASK = TYPES.register("volcano_spark_task", () -> EntityType.Builder.<VolcanoSparkEntity>of(VolcanoSparkEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(1).updateInterval(20).build("thermal_shock_reforged:volcano_spark_task"));
    public static final RegistryObject<EntityType<BloodBulletEntity>> BLOOD_BULLET = TYPES.register("blood_bullet", () -> EntityType.Builder.<BloodBulletEntity>of(BloodBulletEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:blood_bullet"));
    public static final RegistryObject<EntityType<FlareBulletEntity>> FLARE_BULLET = TYPES.register("flare_bullet", () -> EntityType.Builder.<FlareBulletEntity>of(FlareBulletEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:flare_bullet"));
    public static final RegistryObject<EntityType<GrenadeBulletEntity>> GRENADE_BULLET = TYPES.register("grenade_bullet", () -> EntityType.Builder.<GrenadeBulletEntity>of(GrenadeBulletEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:grenade_bullet"));
    public static final RegistryObject<EntityType<VolcanoBulletEntity>> VOLCANO_BULLET = TYPES.register("volcano_bullet", () -> EntityType.Builder.<VolcanoBulletEntity>of(VolcanoBulletEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:volcano_bullet"));
    public static final RegistryObject<EntityType<GhostglassSwordBulletEntity>> GHOSTGLASS_SWORD_BULLET = TYPES.register("ghostglass_sword_bullet", () -> EntityType.Builder.<GhostglassSwordBulletEntity>of(GhostglassSwordBulletEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:ghostglass_sword_bullet"));
    public static final RegistryObject<EntityType<MagnetCrossbowBulletEntity>> MAGNET_CROSSBOW_BULLET = TYPES.register("magnet_crossbow_bullet", () -> EntityType.Builder.<MagnetCrossbowBulletEntity>of(MagnetCrossbowBulletEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:magnet_crossbow_bullet"));
    public static final RegistryObject<EntityType<ThermoblasterBulletEntity>> THERMOBLASTER_BULLET = TYPES.register("thermoblaster_bullet", () -> EntityType.Builder.<ThermoblasterBulletEntity>of(ThermoblasterBulletEntity::new, MobCategory.MISC).sized(.4F, .4F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:thermoblaster_bullet"));
    public static final RegistryObject<EntityType<ThermoblasterShotgunBulletEntity>> THERMOBLASTER_SHOTGUN_BULLET = TYPES.register("thermoblaster_shotgun_bullet", () -> EntityType.Builder.<ThermoblasterShotgunBulletEntity>of(ThermoblasterShotgunBulletEntity::new, MobCategory.MISC).sized(.4F, .4F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:thermoblaster_shotgun_bullet"));
    public static final RegistryObject<EntityType<NetBulletEntity>> NET_BULLET = TYPES.register("net_bullet", () -> EntityType.Builder.<NetBulletEntity>of(NetBulletEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:net_bullet"));
    public static final RegistryObject<EntityType<LiteprismBeamEntity>> LITEPRISM_BEAM = TYPES.register("liteprism_beam", () -> EntityType.Builder.<LiteprismBeamEntity>of(LiteprismBeamEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:liteprism_beam"));
    public static final RegistryObject<EntityType<ThistleBeamEntity>> THISTLE_BEAM = TYPES.register("thistle_beam", () -> EntityType.Builder.<ThistleBeamEntity>of(ThistleBeamEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:thistle_beam"));
    public static final RegistryObject<SimpleParticleType> GREEN_PARTICLE = PARTICLES.register("green_particle", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> ORANGE_RING_BLAST = PARTICLES.register("orange_ring_blast", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> VOLCANO_SPARK = PARTICLES.register("volcano_spark", () -> new SimpleParticleType(false));

    private ProjectileContent() { }
    public static void register(IEventBus bus) {
        TYPES.register(bus); PARTICLES.register(bus);
        bus.addListener((net.minecraftforge.event.entity.EntityAttributeCreationEvent event) -> {
            event.put(MAGNETIC_BOMB.get(), MagneticBombEntity.attributes(false).build());
            event.put(EPSILON_BOMB.get(), MagneticBombEntity.attributes(true).build());
        });
    }
}

package com.hp.thermalshockreforged.entity.sanctum;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class SanctumContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> ERR_EFFECT = PARTICLES.register("err_effect", () -> new net.minecraft.core.particles.SimpleParticleType(false));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> TURQ_EXPLODE = PARTICLES.register("turq_explode", () -> new net.minecraft.core.particles.SimpleParticleType(false));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> FROST_RING = PARTICLES.register("frost_ring", () -> new net.minecraft.core.particles.SimpleParticleType(false));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> FIRE_BOMB_EFFECT = PARTICLES.register("fire_bomb_effect", () -> new net.minecraft.core.particles.SimpleParticleType(false));
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<FireBombItem> FIRE_BOMB = ITEMS.register("fire_bomb", FireBombItem::new);
    public static final RegistryObject<EntityType<PylonCoreActivationEntity>> CORE_ACTIVATION = TYPES.register("pylon_core_activation", () -> EntityType.Builder.<PylonCoreActivationEntity>of(PylonCoreActivationEntity::new, MobCategory.MISC).noSummon().fireImmune().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":pylon_core_activation"));
    public static final RegistryObject<EntityType<FireBombActivationEntity>> FIRE_BOMB_ACTIVATION = TYPES.register("fire_bomb_activation", () -> EntityType.Builder.<FireBombActivationEntity>of(FireBombActivationEntity::new, MobCategory.MISC).noSummon().fireImmune().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":fire_bomb_activation"));
    public static final RegistryObject<EntityType<ErrantEntity>> ERRANT = errant("errant");
    public static final RegistryObject<EntityType<ErrantEntity>> SANCTUM_ERRANT = errant("sanctum_errant");
    public static final RegistryObject<ForgeSpawnEggItem> ERRANT_EGG = ITEMS.register("errant_spawn_egg", () -> new ForgeSpawnEggItem(ERRANT, -1, -1, new Item.Properties()));
    public static final RegistryObject<EntityType<RippleEntity>> RIPPLE = ripple("ripple");
    public static final RegistryObject<EntityType<RippleEntity>> SANCTUM_RIPPLE = ripple("sanctum_ripple");
    public static final RegistryObject<ForgeSpawnEggItem> RIPPLE_EGG = ITEMS.register("ripple_spawn_egg", () -> new ForgeSpawnEggItem(RIPPLE, -1, -1, new Item.Properties()));
    public static final RegistryObject<EntityType<ErrFieldEntity>> ERR = TYPES.register("err", () -> EntityType.Builder.of(ErrFieldEntity::new, MobCategory.MONSTER).sized(1, 2).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":err"));
    public static final RegistryObject<EntityType<RippleCastEntity>> RIPPLE_CAST = TYPES.register("ripple_cast_task", () -> EntityType.Builder.<RippleCastEntity>of(RippleCastEntity::new, MobCategory.MISC).sized(.01F, .01F).clientTrackingRange(1).updateInterval(Integer.MAX_VALUE).build(ThermalShockReforged.MOD_ID + ":ripple_cast_task"));
    public static final RegistryObject<EntityType<FrostilyteGunnerEntity>> FROSTILYTE_GUNNER = TYPES.register("frostilyte_gunner", () -> EntityType.Builder.of(FrostilyteGunnerEntity::new, MobCategory.MONSTER).sized(.6F, 1.7F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":frostilyte_gunner"));
    public static final RegistryObject<ForgeSpawnEggItem> FROSTILYTE_GUNNER_EGG = ITEMS.register("frostilyte_gunner_spawn_egg", () -> new ForgeSpawnEggItem(FROSTILYTE_GUNNER, -1, -1, new Item.Properties()));
    public static final RegistryObject<EntityType<GunnerVolleyEntity>> GUNNER_VOLLEY = TYPES.register("gunner_volley_task", () -> EntityType.Builder.<GunnerVolleyEntity>of(GunnerVolleyEntity::new, MobCategory.MISC).sized(.01F, .01F).clientTrackingRange(1).updateInterval(Integer.MAX_VALUE).build(ThermalShockReforged.MOD_ID + ":gunner_volley_task"));
    public static final RegistryObject<EntityType<KilolyteEntity>> KILOLYTE = TYPES.register("kilolyte", () -> EntityType.Builder.of(KilolyteEntity::new, MobCategory.MONSTER).sized(.6F, 1.7F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":kilolyte"));
    public static final RegistryObject<ForgeSpawnEggItem> KILOLYTE_EGG = ITEMS.register("kilolyte_spawn_egg", () -> new ForgeSpawnEggItem(KILOLYTE, -1, -1, new Item.Properties()));
    public static final RegistryObject<EntityType<KilolyteAttackEntity>> KILOLYTE_ATTACK = TYPES.register("kilolyte_attack_task", () -> EntityType.Builder.<KilolyteAttackEntity>of(KilolyteAttackEntity::new, MobCategory.MISC).sized(.01F, .01F).clientTrackingRange(1).updateInterval(Integer.MAX_VALUE).build(ThermalShockReforged.MOD_ID + ":kilolyte_attack_task"));
    public static final RegistryObject<EntityType<GuardianPylonEntity>> GUARDIAN_PYLON = TYPES.register("guardian_pylon", () -> EntityType.Builder.of(GuardianPylonEntity::new, MobCategory.MONSTER).sized(1, 1).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":guardian_pylon"));
    public static final RegistryObject<ForgeSpawnEggItem> GUARDIAN_PYLON_EGG = ITEMS.register("guardian_pylon_spawn_egg", () -> new ForgeSpawnEggItem(GUARDIAN_PYLON, -1, -1, new Item.Properties()));
    public static final RegistryObject<EntityType<PylonActivationEntity>> PYLON_ACTIVATION = TYPES.register("pylon_activation_task", () -> EntityType.Builder.<PylonActivationEntity>of(PylonActivationEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":pylon_activation_task"));
    private static RegistryObject<EntityType<RippleEntity>> ripple(String name) {
        return TYPES.register(name, () -> EntityType.Builder.of(RippleEntity::new, MobCategory.MONSTER).sized(.6F, 2).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":" + name));
    }
    private SanctumContent() { }
    private static RegistryObject<EntityType<ErrantEntity>> errant(String name) {
        return TYPES.register(name, () -> EntityType.Builder.of(ErrantEntity::new, MobCategory.MONSTER).sized(.8F, 1.9F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":" + name));
    }
    public static void register(IEventBus bus) {
        TYPES.register(bus);
        PARTICLES.register(bus);
        ITEMS.register(bus);
        bus.addListener(SanctumContent::attributes);
        bus.addListener(SanctumContent::placements);
        MinecraftForge.EVENT_BUS.addListener(SanctumContent::attack);
    }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GUARDIAN_PYLON.get(), GuardianPylonEntity.createAttributes().build());
        event.put(KILOLYTE.get(), KilolyteEntity.createAttributes().build());
        event.put(FROSTILYTE_GUNNER.get(), FrostilyteGunnerEntity.createAttributes().build());
        event.put(RIPPLE.get(), RippleEntity.createAttributes(false).build());
        event.put(SANCTUM_RIPPLE.get(), RippleEntity.createAttributes(true).build());
        event.put(ERR.get(), ErrFieldEntity.createAttributes().build());
        event.put(ERRANT.get(), ErrantEntity.createAttributes(false).build());
        event.put(SANCTUM_ERRANT.get(), ErrantEntity.createAttributes(true).build());
    }
    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(ERRANT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random) && Mob.checkMobSpawnRules(type, level, reason, pos, random), SpawnPlacementRegisterEvent.Operation.REPLACE);
        for (var type : java.util.List.of(RIPPLE, SANCTUM_RIPPLE)) event.register(type.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (entityType, level, reason, pos, random) -> {
                    if (!level.getLevelData().isThundering() && !level.getLevelData().isRaining()) return false;
                    var ground = net.minecraft.core.Registry.BLOCK.getKey(level.getBlockState(pos.below()).getBlock());
                    return ground.getNamespace().equals(ThermalShockReforged.MOD_ID) && (ground.getPath().equals("snowy_shale") || ground.getPath().equals("snowy_cobalt"));
                }, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
    private static void attack(AttackAttemptEvent event) {
        if (event.getSource().getEntity() instanceof KilolyteEntity kilolyte) { event.setCanceled(true); kilolyte.beginAttack(event.getEntity()); }
        if (event.getSource().getEntity() instanceof FrostilyteGunnerEntity gunner) { event.setCanceled(true); gunner.beginAttack(event.getEntity()); }
        if (event.getSource().getEntity() instanceof RippleEntity ripple) { event.setCanceled(true); ripple.beginAttack(event.getEntity()); }
        if (event.getSource().getEntity() instanceof ErrantEntity errant) { event.setCanceled(true); errant.beginAttack(event.getEntity()); }
    }
}

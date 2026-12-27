package com.hp.thermalshockreforged.entity.protoi;
import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
public final class ProtoiContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<ProtoiGammaEntity>> GAMMA = TYPES.register("protoi_gamma", () -> EntityType.Builder.of(ProtoiGammaEntity::new, MobCategory.AMBIENT).sized(.9F, .7F).clientTrackingRange(32).updateInterval(3).fireImmune().build("thermal_shock_reforged:protoi_gamma"));
    public static final RegistryObject<EntityType<ProtoiSunbeamEntity>> SUNBEAM = TYPES.register("protoi_sunbeam", () -> EntityType.Builder.of(ProtoiSunbeamEntity::new, MobCategory.AMBIENT).sized(3, 3).setShouldReceiveVelocityUpdates(true).clientTrackingRange(32).updateInterval(3).fireImmune().build("thermal_shock_reforged:protoi_sunbeam"));
    public static final RegistryObject<EntityType<SunbeamAttackEntity>> SUNBEAM_ATTACK = TYPES.register("sunbeam_attack_task", () -> EntityType.Builder.<SunbeamAttackEntity>of(SunbeamAttackEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":sunbeam_attack_task"));
    public static final RegistryObject<EntityType<ProtoiDeltaEntity>> DELTA = TYPES.register("protoi_delta", () -> EntityType.Builder.of(ProtoiDeltaEntity::new, MobCategory.AMBIENT).sized(3, 3).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).fireImmune().build("thermal_shock_reforged:protoi_delta"));
    public static final RegistryObject<EntityType<DeltaVolleyEntity>> DELTA_VOLLEY = TYPES.register("delta_volley_task", () -> EntityType.Builder.<DeltaVolleyEntity>of(DeltaVolleyEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":delta_volley_task"));
    public static final RegistryObject<EntityType<SunbeamBulletEntity>> SUNBEAM_BULLET = TYPES.register("sunbeam_bullet", () -> EntityType.Builder.<SunbeamBulletEntity>of(SunbeamBulletEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:sunbeam_bullet"));
    public static final RegistryObject<EntityType<ProtoiEpsilonEntity>> EPSILON = TYPES.register("protoi_epsilon", () -> EntityType.Builder.of(ProtoiEpsilonEntity::new, MobCategory.AMBIENT).sized(2, 2).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:protoi_epsilon"));
    public static final RegistryObject<EntityType<EpsilonAttackEntity>> EPSILON_ATTACK = TYPES.register("epsilon_attack_task", () -> EntityType.Builder.<EpsilonAttackEntity>of(EpsilonAttackEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":epsilon_attack_task"));
    public static final RegistryObject<Item> GAMMA_EGG = ITEMS.register("protoi_gamma_spawn_egg", () -> new ForgeSpawnEggItem(GAMMA, -1, -1, new Item.Properties()));
    public static final RegistryObject<Item> DELTA_EGG = ITEMS.register("protoi_delta_spawn_egg", () -> new ForgeSpawnEggItem(DELTA, -1, -1, new Item.Properties()));
    public static final RegistryObject<Item> EPSILON_EGG = ITEMS.register("protoi_epsilon_spawn_egg", () -> new ForgeSpawnEggItem(EPSILON, -1, -1, new Item.Properties()));
    public static final RegistryObject<Item> SUNBEAM_EGG = ITEMS.register("protoi_sunbeam_spawn_egg", () -> new ForgeSpawnEggItem(SUNBEAM, -1, -1, new Item.Properties()));
    private ProtoiContent() { }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(ProtoiContent::attributes); bus.addListener(ProtoiContent::placements); MinecraftForge.EVENT_BUS.addListener(ProtoiContent::attack); }
    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(EPSILON.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> pos.getY() >= 90, SpawnPlacementRegisterEvent.Operation.REPLACE);
        for (var type : java.util.List.of(GAMMA, DELTA)) event.register(type.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (entityType, level, reason, pos, random) -> {
            var below = net.minecraft.core.Registry.BLOCK.getKey(level.getBlockState(pos.below()).getBlock());
            return below.getNamespace().equals(ThermalShockReforged.MOD_ID) && java.util.Set.of("snowy_shale", "grassy_shale", "snowy_cobalt", "snowy_sanctum_bricks").contains(below.getPath()) && level.canSeeSkyFromBelowWater(pos);
        }, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
    private static void attack(AttackAttemptEvent event) {
        if (event.getSource().getEntity() instanceof ProtoiEpsilonEntity epsilon) { event.setCanceled(true); epsilon.beginAttack(event.getEntity()); }
        if (event.getSource().getDirectEntity() instanceof ProtoiDeltaEntity delta) { event.setCanceled(true); delta.beginAttack(event.getEntity()); }
        if (event.getSource().getDirectEntity() instanceof ProtoiSunbeamEntity sunbeam) { event.setCanceled(true); sunbeam.beginAttack(event.getEntity()); }
    }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(GAMMA.get(), ProtoiGammaEntity.createAttributes().build()); event.put(DELTA.get(), ProtoiDeltaEntity.createAttributes().build()); event.put(EPSILON.get(), ProtoiEpsilonEntity.createAttributes().build()); event.put(SUNBEAM.get(), ProtoiSunbeamEntity.createAttributes().build()); }
}

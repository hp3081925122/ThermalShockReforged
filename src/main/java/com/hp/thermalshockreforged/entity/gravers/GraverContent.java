package com.hp.thermalshockreforged.entity.gravers;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.registries.*;

public final class GraverContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<GraverEntity>> GRAVER = TYPES.register("graver", () -> EntityType.Builder.of(GraverEntity::new, MobCategory.MONSTER).sized(.6F, 1.7F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("graver").toString()));
    public static final RegistryObject<EntityType<NeonLimeGraverEntity>> NEON = TYPES.register("neon_lime_graver", () -> EntityType.Builder.of(NeonLimeGraverEntity::new, MobCategory.MONSTER).sized(.6F, 1.7F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("neon_lime_graver").toString()));
    public static final RegistryObject<EntityType<AssimilatorEntity>> ASSIMILATOR = TYPES.register("assimilator", () -> EntityType.Builder.of(AssimilatorEntity::new, MobCategory.MONSTER).sized(.6F, .5F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("assimilator").toString()));
    public static final RegistryObject<EntityType<AssimilatedGraverEntity>> ASSIMILATED = TYPES.register("assimilated_graver", () -> EntityType.Builder.of(AssimilatedGraverEntity::new, MobCategory.MONSTER).sized(.6F, 1.7F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("assimilated_graver").toString()));
    public static final RegistryObject<EntityType<RazoraptorEntity>> RAZORAPTOR = TYPES.register("razoraptor", () -> EntityType.Builder.of(RazoraptorEntity::new, MobCategory.AMBIENT).sized(1.3F, 2.6F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(id("razoraptor").toString()));
    public static final RegistryObject<EntityType<RazoraptorStrikeEntity>> STRIKE = TYPES.register("razoraptor_strike_task", () -> EntityType.Builder.<RazoraptorStrikeEntity>of(RazoraptorStrikeEntity::new, MobCategory.MISC).noSummon().sized(.1F, .1F).clientTrackingRange(1).updateInterval(Integer.MAX_VALUE).build(id("razoraptor_strike_task").toString()));
    static {
        ITEMS.register("graver_spawn_egg", () -> new ForgeSpawnEggItem(GRAVER, -1, -1, new Item.Properties()));
        ITEMS.register("assimilator_spawn_egg", () -> new ForgeSpawnEggItem(ASSIMILATOR, -1, -1, new Item.Properties()));
        ITEMS.register("assimilated_graver_spawn_egg", () -> new ForgeSpawnEggItem(ASSIMILATED, -1, -1, new Item.Properties()));
        ITEMS.register("razoraptor_spawn_egg", () -> new ForgeSpawnEggItem(RAZORAPTOR, -1, -1, new Item.Properties()));
    }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) {
        TYPES.register(bus); ITEMS.register(bus);
        bus.addListener(GraverContent::attributes); bus.addListener(GraverContent::placements);
        MinecraftForge.EVENT_BUS.addListener(GraverContent::attack);
    }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GRAVER.get(), GraverFamilyEntity.createAttributes(0).build());
        event.put(NEON.get(), GraverFamilyEntity.createAttributes(1).build());
        event.put(ASSIMILATOR.get(), GraverFamilyEntity.createAttributes(2).build());
        event.put(ASSIMILATED.get(), GraverFamilyEntity.createAttributes(3).build());
        event.put(RAZORAPTOR.get(), GraverFamilyEntity.createAttributes(4).build());
    }
    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(GRAVER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GraverContent::darkSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ASSIMILATOR.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GraverContent::darkSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ASSIMILATED.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, GraverContent::darkSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(RAZORAPTOR.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
    private static boolean darkSpawn(EntityType<? extends Monster> type, net.minecraft.world.level.ServerLevelAccessor level, MobSpawnType reason, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) { return level.getDifficulty() != Difficulty.PEACEFUL && (com.hp.thermalshockreforged.backport.SpawnHooks.isTrial(reason) || Monster.isDarkEnoughToSpawn(level, pos, random)) && Mob.checkMobSpawnRules(type, level, reason, pos, random); }
    private static void attack(AttackAttemptEvent event) { if (event.getSource().getEntity() instanceof RazoraptorEntity razoraptor) { event.setCanceled(true); razoraptor.beginAttack(event.getEntity()); } }
    private GraverContent() { }
}

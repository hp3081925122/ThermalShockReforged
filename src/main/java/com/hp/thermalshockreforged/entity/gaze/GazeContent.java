package com.hp.thermalshockreforged.entity.gaze;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import com.hp.thermalshockreforged.content.terrain.TerrainContent;
import net.minecraft.core.particles.*;
import net.minecraft.core.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.registries.*;

public final class GazeContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<LanternbearerEntity>> LANTERNBEARER = TYPES.register("lanternbearer", () -> EntityType.Builder.of(LanternbearerEntity::new, MobCategory.MONSTER).sized(.6F, 1.7F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(16).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":lanternbearer"));
    public static final RegistryObject<EntityType<LensEntity>> LENS = TYPES.register("lens", () -> EntityType.Builder.of(LensEntity::new, MobCategory.MONSTER).sized(.6F, 1.8F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":lens"));
    public static final RegistryObject<EntityType<SpiritEntity>> SPIRIT = TYPES.register("spirit", () -> EntityType.Builder.of(SpiritEntity::new, MobCategory.MONSTER).sized(.8F, .8F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":spirit"));
    public static final RegistryObject<EntityType<LanternDeathEntity>> LANTERN_DEATH = TYPES.register("lantern_death_task", () -> EntityType.Builder.<LanternDeathEntity>of(LanternDeathEntity::new, MobCategory.MISC).noSummon().sized(.1F, .1F).clientTrackingRange(1).updateInterval(Integer.MAX_VALUE).build(ThermalShockReforged.MOD_ID + ":lantern_death_task"));
    public static final RegistryObject<SimpleParticleType> LENS_VISAGE_1 = PARTICLES.register("lens_visage_1", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> LENS_VISAGE_2 = PARTICLES.register("lens_visage_2", () -> new SimpleParticleType(true));
    static {
        ITEMS.register("lanternbearer_spawn_egg", () -> new ForgeSpawnEggItem(LANTERNBEARER, -1, -1, new Item.Properties()));
        ITEMS.register("lens_spawn_egg", () -> new ForgeSpawnEggItem(LENS, -1, -1, new Item.Properties()));
        ITEMS.register("spirit_spawn_egg", () -> new ForgeSpawnEggItem(SPIRIT, -1, -1, new Item.Properties()));
    }
    private GazeContent() { }
    public static void register(IEventBus bus) {
        TYPES.register(bus); ITEMS.register(bus); PARTICLES.register(bus);
        bus.addListener(GazeContent::attributes); bus.addListener(GazeContent::placements);
        MinecraftForge.EVENT_BUS.addListener(GazeContent::attack);
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> LensEntity.clearGazeCache());
    }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(LANTERNBEARER.get(), LanternbearerEntity.createAttributes().build());
        event.put(LENS.get(), LensEntity.createAttributes().build());
        event.put(SPIRIT.get(), SpiritEntity.createAttributes().build());
    }
    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(LANTERNBEARER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random) && Mob.checkMobSpawnRules(type, level, reason, pos, random), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(SPIRIT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random) && Mob.checkMobSpawnRules(type, level, reason, pos, random), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(LENS.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> (level.getLevelData().isThundering() || level.getLevelData().isRaining()) && (level.getBlockState(pos.below()).is(TerrainContent.SNOWY_SHALE.get()) || level.getBlockState(pos.below()).is(TerrainContent.SNOWY_COBALT.get())), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
    private static void attack(AttackAttemptEvent event) {
        if (event.getEntity() instanceof Player player && event.getSource().getEntity() instanceof SpiritEntity spirit) { event.setCanceled(true); spirit.beginAttack(player); }
    }
}

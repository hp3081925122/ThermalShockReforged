package com.hp.thermalshockreforged.entity.magnetite;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class MagnetiteContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<MagnetiteEntity>> MAGNETITE = TYPES.register("magnetite", () -> EntityType.Builder.of(MagnetiteEntity::new, MobCategory.MONSTER).sized(.8F, 2).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:magnetite"));
    public static final RegistryObject<EntityType<MagnetiteBulletEntity>> BULLET = TYPES.register("magnetite_bullet", () -> EntityType.Builder.<MagnetiteBulletEntity>of(MagnetiteBulletEntity::new, MobCategory.MISC).sized(.5F, .5F).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:magnetite_bullet"));
    public static final RegistryObject<Item> EGG = ITEMS.register("magnetite_spawn_egg", () -> new ForgeSpawnEggItem(MAGNETITE, -1, -1, new Item.Properties()));
    private MagnetiteContent() { }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(MagnetiteContent::attributes); bus.addListener(MagnetiteContent::placements); }
    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(MAGNETITE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random) && Mob.checkMobSpawnRules(type, level, reason, pos, random), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(MAGNETITE.get(), MagnetiteEntity.createAttributes().build()); }
}

package com.hp.thermalshockreforged.entity.pots;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.*;

public final class PotContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<SkullscorEntity>> SKULLSCOR = TYPES.register("skullscor", () -> EntityType.Builder.of(SkullscorEntity::new, MobCategory.MONSTER).sized(1, 0.6F).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":skullscor"));
    public static final RegistryObject<ForgeSpawnEggItem> SKULLSCOR_EGG = ITEMS.register("skullscor_spawn_egg", () -> new ForgeSpawnEggItem(SKULLSCOR, -1, -1, new Item.Properties()));
    private PotContent() { }
    public static void register(IEventBus bus) {
        TYPES.register(bus); ITEMS.register(bus);
        bus.addListener(PotContent::attributes); bus.addListener(PotContent::placements);
    }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(SKULLSCOR.get(), SkullscorEntity.createAttributes().build()); }
    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(SKULLSCOR.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL && (com.hp.thermalshockreforged.backport.SpawnHooks.isTrial(reason) || Monster.isDarkEnoughToSpawn(level, pos, random))
                        && Mob.checkMobSpawnRules(type, level, reason, pos, random), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}

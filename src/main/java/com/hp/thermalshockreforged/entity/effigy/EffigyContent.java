package com.hp.thermalshockreforged.entity.effigy;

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

public final class EffigyContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<EffigyEntity>> EFFIGY = TYPES.register("effigy", () -> EntityType.Builder.of(EffigyEntity::new, MobCategory.MONSTER).sized(1, 2.9F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":effigy"));
    public static final RegistryObject<EntityType<EffigyStrikeEntity>> STRIKE = TYPES.register("effigy_strike_task", () -> EntityType.Builder.<EffigyStrikeEntity>of(EffigyStrikeEntity::new, MobCategory.MISC).noSummon().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":effigy_strike_task"));
    static { ITEMS.register("effigy_spawn_egg", () -> new ForgeSpawnEggItem(EFFIGY, -1, -1, new Item.Properties())); }
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) { TYPES.register(bus); ITEMS.register(bus); bus.addListener(EffigyContent::attributes); bus.addListener(EffigyContent::placements); MinecraftForge.EVENT_BUS.addListener(EffigyContent::attack); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(EFFIGY.get(), EffigyEntity.attributes().build()); }
    private static void placements(SpawnPlacementRegisterEvent event) {
        event.register(EFFIGY.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL && (com.hp.thermalshockreforged.backport.SpawnHooks.isTrial(reason) || Monster.isDarkEnoughToSpawn(level, pos, random)) && Mob.checkMobSpawnRules(type, level, reason, pos, random), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
    private static void attack(AttackAttemptEvent event) { if (event.getSource().getEntity() instanceof EffigyEntity caster) { event.setCanceled(true); caster.beginAttack(event.getEntity()); } }
    private EffigyContent() { }
}

package com.hp.thermalshockreforged.entity.moonoid;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.combat.AttackAttemptEvent;
import com.hp.thermalshockreforged.entity.starrite.StarriteEntity;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class LunarFaunaContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<MoonoidEntity>> MOONOID = TYPES.register("moonoid", () -> EntityType.Builder.of(MoonoidEntity::new, MobCategory.MONSTER).sized(.4F, .4F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":moonoid"));
    public static final RegistryObject<EntityType<StarriteEntity>> STARRITE = TYPES.register("starrite", () -> EntityType.Builder.of(StarriteEntity::new, MobCategory.MONSTER).sized(.4F, .4F).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":starrite"));
    public static void register(IEventBus bus) { TYPES.register(bus); bus.addListener(LunarFaunaContent::attributes); MinecraftForge.EVENT_BUS.addListener(LunarFaunaContent::attack); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(MOONOID.get(), MoonoidEntity.attributes().build()); event.put(STARRITE.get(), StarriteEntity.attributes().build()); }
    private static void attack(AttackAttemptEvent event) { if (event.getEntity() instanceof MoonoidEntity && event.getSource().getEntity() instanceof StarriteEntity) event.setCanceled(true); }
    private LunarFaunaContent() { }
}

package com.hp.thermalshockreforged.entity.icidroviathan;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class IcidroviathanContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<IcidroviathanEntity>> ICIDROVIATHAN = TYPES.register("icidroviathan", () -> EntityType.Builder.of(IcidroviathanEntity::new, MobCategory.MONSTER).sized(2, 1.5F).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build(ThermalShockReforged.MOD_ID + ":icidroviathan"));
    public static void register(IEventBus bus) { TYPES.register(bus); bus.addListener(IcidroviathanContent::attributes); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(ICIDROVIATHAN.get(), IcidroviathanEntity.attributes().build()); }
    private IcidroviathanContent() { }
}

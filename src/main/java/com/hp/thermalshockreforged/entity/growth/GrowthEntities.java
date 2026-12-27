package com.hp.thermalshockreforged.entity.growth;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class GrowthEntities {
    private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY,ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<GelshooterEntity>> GELSHOOTER=TYPES.register("gelshooter",()->EntityType.Builder.of(GelshooterEntity::new,MobCategory.MONSTER).sized(.7f,.7f).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).build("thermal_shock_reforged:gelshooter"));
    public static final RegistryObject<EntityType<GelshooterBulletEntity>> GELSHOOTER_BULLET=TYPES.register("gelshooter_bullet",()->EntityType.Builder.<GelshooterBulletEntity>of(GelshooterBulletEntity::new,MobCategory.MISC).sized(.5f,.5f).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(1).build("thermal_shock_reforged:gelshooter_bullet"));
    public static void register(IEventBus bus) { TYPES.register(bus); bus.addListener(GrowthEntities::attributes); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(GELSHOOTER.get(),GelshooterEntity.createAttributes().build()); }
}

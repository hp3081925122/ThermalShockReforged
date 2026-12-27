package com.hp.thermalshockreforged.entity.giantlaser;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.*;

public final class GiantLaserTestContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<GiantLaserTestEntity>> GIANT_LASER = TYPES.register("giant_laser_test", () -> EntityType.Builder.of(GiantLaserTestEntity::new, MobCategory.MONSTER).sized(3, 10).fireImmune().setShouldReceiveVelocityUpdates(true).clientTrackingRange(512).updateInterval(3).build(id("giant_laser_test").toString()));
    public static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    public static void register(IEventBus bus) { TYPES.register(bus); bus.addListener(GiantLaserTestContent::attributes); }
    private static void attributes(EntityAttributeCreationEvent event) { event.put(GIANT_LASER.get(), GiantLaserTestEntity.createAttributes().build()); }
    private GiantLaserTestContent() { }
}

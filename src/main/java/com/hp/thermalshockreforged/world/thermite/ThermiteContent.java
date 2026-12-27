package com.hp.thermalshockreforged.world.thermite;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class ThermiteContent {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<ThermiteDetonationEntity>> DETONATION = TYPES.register("thermite_detonation", () -> EntityType.Builder.of(ThermiteDetonationEntity::new, MobCategory.MISC).noSummon().fireImmune().sized(0.01F, 0.01F).clientTrackingRange(0).updateInterval(20).build(ThermalShockReforged.MOD_ID + ":thermite_detonation"));
    private ThermiteContent() { }
    public static void register(IEventBus bus) { TYPES.register(bus); }
}

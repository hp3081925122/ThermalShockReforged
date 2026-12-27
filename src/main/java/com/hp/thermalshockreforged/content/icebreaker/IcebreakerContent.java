package com.hp.thermalshockreforged.content.icebreaker;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class IcebreakerContent {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registry.ENTITY_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<EntityType<IcebreakerPulseEntity>> ICEBREAKER_PULSE = ENTITIES.register("icebreaker_pulse", () -> EntityType.Builder.of(IcebreakerPulseEntity::new, MobCategory.MISC)
            .noSummon().fireImmune().sized(.01F, .01F).clientTrackingRange(0).updateInterval(20)
            .build(new ResourceLocation(ThermalShockReforged.MOD_ID, "icebreaker_pulse").toString()));

    private IcebreakerContent() { }
    public static void register(IEventBus bus) { ENTITIES.register(bus); }
}

package com.hp.thermalshockreforged.content.status.aura;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.particles.*;
import net.minecraft.core.Registry;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class AuraContent {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registry.MOB_EFFECT_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<MobEffect> DAMAGING_AURA = EFFECTS.register("damaging_aura", DamagingAuraEffect::new);
    public static final RegistryObject<SimpleParticleType> BLOOMER_AURA = PARTICLES.register("bloomer_aura", () -> new SimpleParticleType(true));
    private AuraContent() { }
    public static void register(IEventBus bus) { EFFECTS.register(bus); PARTICLES.register(bus); }
}

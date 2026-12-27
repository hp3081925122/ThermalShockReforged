package com.hp.thermalshockreforged.content.status;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.*;

public final class StatusContent {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registry.MOB_EFFECT_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registry.POTION_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<MobEffect> PARRYING = EFFECTS.register("parrying", () -> new PlayerStatusEffect(MobEffectCategory.BENEFICIAL, -1, PlayerStatusEffect.Action.NONE, false));
    public static final RegistryObject<MobEffect> KNIGHTS_EDGE_CHARGE = EFFECTS.register("knights_edge_charge", () -> new PlayerStatusEffect(MobEffectCategory.BENEFICIAL, -1, PlayerStatusEffect.Action.NONE, true));
    public static final RegistryObject<MobEffect> INFECTED = EFFECTS.register("infected", InfectedEffect::new);
    public static final RegistryObject<MobEffect> STUNNED = EFFECTS.register("stunned", () -> new ControlEffect(false));
    public static final RegistryObject<MobEffect> TREMORS = EFFECTS.register("tremors", () -> new ControlEffect(true));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> BLOOD_SPIRAL = PARTICLES.register("blood_spiral", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> BLOOD_ATTACK = PARTICLES.register("blood_attack", () -> new net.minecraft.core.particles.SimpleParticleType(true));
    public static final RegistryObject<MobEffect> TIMED_HEAL = EFFECTS.register("timed_heal", () -> new PlayerStatusEffect(MobEffectCategory.HARMFUL, -10079233, PlayerStatusEffect.Action.NONE, false));
    public static final RegistryObject<MobEffect> COOLDOWN = EFFECTS.register("cooldown", () -> new MobEffect(MobEffectCategory.NEUTRAL, -1) {
        @Override public java.util.List<net.minecraft.world.item.ItemStack> getCurativeItems() { return new java.util.ArrayList<>(); }
    });
    public static final RegistryObject<MobEffect> FROSTBITE = EFFECTS.register("frostbite", () -> new PlayerStatusEffect(MobEffectCategory.HARMFUL, -13464321, PlayerStatusEffect.Action.NONE, false));
    public static final RegistryObject<MobEffect> COCOA_EFFECT = EFFECTS.register("cocoa_effect", () -> new PlayerStatusEffect(MobEffectCategory.BENEFICIAL, -1935513, PlayerStatusEffect.Action.WARM, true));
    public static final RegistryObject<MobEffect> ANTITOXIN_EFFECT = EFFECTS.register("antitoxin_effect", () -> new PlayerStatusEffect(MobEffectCategory.BENEFICIAL, -65383, PlayerStatusEffect.Action.ANTITOXIN, true));
    public static final RegistryObject<MobEffect> PURIFIED = EFFECTS.register("purified", () -> new PlayerStatusEffect(MobEffectCategory.BENEFICIAL, -13369600, PlayerStatusEffect.Action.ANTITOXIN, true));
    public static final RegistryObject<MobEffect> ELECTRIFIED = EFFECTS.register("electrified", () -> new PlayerStatusEffect(MobEffectCategory.HARMFUL, -13369345, PlayerStatusEffect.Action.NONE, true));
    public static final RegistryObject<Item> COCOA = ITEMS.register("cocoa", CocoaItem::new);
    public static final RegistryObject<Item> PANACEA = ITEMS.register("panacea", PanaceaItem::new);
    public static final RegistryObject<Potion> ELECTRIFYING = POTIONS.register("electrifying", () -> new Potion(new MobEffectInstance(ELECTRIFIED.get(), 360, 1, false, true)));

    private StatusContent() { }

    public static void register(IEventBus bus) {
        EFFECTS.register(bus);
        ITEMS.register(bus);
        POTIONS.register(bus);
        PARTICLES.register(bus);
        MinecraftForge.EVENT_BUS.addListener(StatusEvents::onHeal);
        MinecraftForge.EVENT_BUS.addListener(StatusEvents::onDamage);
        MinecraftForge.EVENT_BUS.addListener(InfectionStatus::tick);
        MinecraftForge.EVENT_BUS.addListener(InfectionStatus::leave);
        MinecraftForge.EVENT_BUS.addListener(InfectionStatus::join);

    }
}

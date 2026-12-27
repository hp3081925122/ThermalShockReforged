package com.hp.thermalshockreforged.content;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModEffects {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registry.MOB_EFFECT_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<MobEffect> HEART_BOOST = EFFECTS.register("heart_boost", HeartBoostEffect::new);

    private ModEffects() { }

    public static void register(IEventBus bus) { EFFECTS.register(bus); }

    private static final class HeartBoostEffect extends MobEffect {
        private HeartBoostEffect() {
            super(MobEffectCategory.BENEFICIAL, 0xFF6699);
            addAttributeModifier(Attributes.MAX_HEALTH, "705e0cef-b96e-4279-a803-524bf3513023", 4, AttributeModifier.Operation.ADDITION);
        }
    }
}

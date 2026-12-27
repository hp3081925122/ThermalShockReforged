package com.hp.thermalshockreforged.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = net.minecraft.world.effect.MobEffect.class, remap = false)
public interface MobEffectExtensionAccess {
    @Accessor("effectRenderer") void thermalShockReforged$setExtensions(Object extensions);
}

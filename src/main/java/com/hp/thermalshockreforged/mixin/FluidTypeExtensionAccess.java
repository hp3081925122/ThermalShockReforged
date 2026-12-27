package com.hp.thermalshockreforged.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = net.minecraftforge.fluids.FluidType.class, remap = false)
public interface FluidTypeExtensionAccess {
    @Accessor("renderProperties") void thermalShockReforged$setExtensions(Object extensions);
}

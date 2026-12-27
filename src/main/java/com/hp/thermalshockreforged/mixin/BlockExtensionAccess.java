package com.hp.thermalshockreforged.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = net.minecraft.world.level.block.Block.class, remap = false)
public interface BlockExtensionAccess {
    @Accessor("renderProperties") void thermalShockReforged$setExtensions(Object extensions);
}

package com.hp.thermalshockreforged.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = net.minecraft.world.item.Item.class, remap = false)
public interface ItemExtensionAccess {
    @Accessor("renderProperties") void thermalShockReforged$setExtensions(Object extensions);
}

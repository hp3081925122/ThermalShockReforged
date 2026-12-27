package com.hp.thermalshockreforged.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(net.minecraft.world.item.alchemy.PotionBrewing.class)
public interface BrewingAccess {
    @Invoker("addMix")
    static void invokeAddMix(net.minecraft.world.item.alchemy.Potion input, net.minecraft.world.item.Item reagent, net.minecraft.world.item.alchemy.Potion output) { throw new AssertionError(); }
}

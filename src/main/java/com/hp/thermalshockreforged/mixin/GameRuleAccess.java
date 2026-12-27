package com.hp.thermalshockreforged.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(net.minecraft.world.level.GameRules.BooleanValue.class)
public interface GameRuleAccess {
    @Invoker("create")
    static net.minecraft.world.level.GameRules.Type<net.minecraft.world.level.GameRules.BooleanValue> invokeCreate(boolean value) { throw new AssertionError(); }
}

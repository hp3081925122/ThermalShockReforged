package com.hp.thermalshockreforged.mixin;

import com.hp.thermalshockreforged.backport.EntityTickEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class ServerEntityTickMixin {
    @Inject(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V", shift = At.Shift.AFTER))
    private void thermalShockReforged$afterTick(Entity entity, CallbackInfo callback) {
        if (entity instanceof LivingEntity) MinecraftForge.EVENT_BUS.post(new EntityTickEvent.Post(entity));
    }

    @Inject(method = "tickPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;rideTick()V", shift = At.Shift.AFTER))
    private void thermalShockReforged$afterRideTick(Entity vehicle, Entity entity, CallbackInfo callback) {
        if (entity instanceof LivingEntity) MinecraftForge.EVENT_BUS.post(new EntityTickEvent.Post(entity));
    }
}

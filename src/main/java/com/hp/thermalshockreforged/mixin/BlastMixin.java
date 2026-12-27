package com.hp.thermalshockreforged.mixin;

import com.hp.thermalshockreforged.backport.Blast;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(Explosion.class)
public abstract class BlastMixin {
    @Shadow @Final private ExplosionDamageCalculator damageCalculator;

    @Redirect(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean thermalShockReforged$damage(Entity entity, DamageSource source, float damage) {
        return entity.hurt(source, damageCalculator instanceof Blast blast ? blast.getEntityDamageAmount(damage, entity) : damage);
    }

    @Redirect(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void thermalShockReforged$push(Entity entity, Vec3 velocity) {
        if (damageCalculator instanceof Blast blast) {
            Vec3 prior = entity.getDeltaMovement();
            velocity = prior.add(velocity.subtract(prior).scale(blast.getKnockbackMultiplier(entity)));
        }
        entity.setDeltaMovement(velocity);
    }

    @Redirect(method = "explode", at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object thermalShockReforged$player(Map<Object,Object> players, Object player, Object impulse) {
        if (damageCalculator instanceof Blast blast && player instanceof Entity entity && impulse instanceof Vec3 vector) {
            impulse = vector.scale(blast.getKnockbackMultiplier(entity));
        }
        return players.put(player, impulse);
    }
}

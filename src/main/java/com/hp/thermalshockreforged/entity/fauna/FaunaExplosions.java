package com.hp.thermalshockreforged.entity.fauna;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.*;

final class FaunaExplosions {
    private FaunaExplosions() { }

    static void explode(LivingEntity owner, float radius) {
        double attack = owner.getAttributeValue(Attributes.ATTACK_DAMAGE);
        var calculator = new com.hp.thermalshockreforged.backport.Blast() {
            @Override
            public float getEntityDamageAmount(float originalDamage, Entity target) {
                return (float) (originalDamage * attack);
            }

            @Override
            public float getKnockbackMultiplier(Entity target) {
                return target instanceof LivingEntity living ? (float) (0.6 * (1 - living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE))) : 0.6F;
            }
        };
        owner.getLevel().explode(null, null, calculator, owner.getX(), owner.getY(), owner.getZ(), radius, false, com.hp.thermalshockreforged.backport.Blast.interaction(owner.getLevel()));
    }
}

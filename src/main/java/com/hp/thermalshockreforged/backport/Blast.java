package com.hp.thermalshockreforged.backport;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameRules;

public abstract class Blast extends ExplosionDamageCalculator {
    public abstract float getEntityDamageAmount(float originalDamage, Entity target);
    public abstract float getKnockbackMultiplier(Entity target);

    public static Explosion.BlockInteraction interaction(Level level) {
        return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) ? Explosion.BlockInteraction.DESTROY : Explosion.BlockInteraction.NONE;
    }
}

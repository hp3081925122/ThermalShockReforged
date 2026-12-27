package com.hp.thermalshockreforged.combat;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.event.entity.living.LivingEvent;

@Cancelable
public final class AttackAttemptEvent extends LivingEvent {
    private final DamageSource source;
    private final float amount;

    public AttackAttemptEvent(LivingEntity entity, DamageSource source, float amount) {
        super(entity);
        this.source = source;
        this.amount = amount;
    }

    public DamageSource getSource() { return source; }
    public float getAmount() { return amount; }
}

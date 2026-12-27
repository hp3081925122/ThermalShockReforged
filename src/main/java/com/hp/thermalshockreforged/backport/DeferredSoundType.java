package com.hp.thermalshockreforged.backport;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;

public final class DeferredSoundType extends SoundType {
    private final Supplier<SoundEvent> broken, step, place, hit, fall;

    public DeferredSoundType(float volume, float pitch, Supplier<SoundEvent> broken, Supplier<SoundEvent> step,
                             Supplier<SoundEvent> place, Supplier<SoundEvent> hit, Supplier<SoundEvent> fall) {
        super(volume, pitch, SoundEvents.STONE_BREAK, SoundEvents.STONE_STEP, SoundEvents.STONE_PLACE, SoundEvents.STONE_HIT, SoundEvents.STONE_FALL);
        this.broken = broken;
        this.step = step;
        this.place = place;
        this.hit = hit;
        this.fall = fall;
    }

    @Override public SoundEvent getBreakSound() { return broken.get(); }
    @Override public SoundEvent getStepSound() { return step.get(); }
    @Override public SoundEvent getPlaceSound() { return place.get(); }
    @Override public SoundEvent getHitSound() { return hit.get(); }
    @Override public SoundEvent getFallSound() { return fall.get(); }
}

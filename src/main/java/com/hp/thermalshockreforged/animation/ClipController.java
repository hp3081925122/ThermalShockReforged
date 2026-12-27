package com.hp.thermalshockreforged.animation;

import java.util.HashMap;
import java.util.Map;
import software.bernie.geckolib3.core.AnimationState;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;

public class ClipController<T extends IAnimatable> extends AnimationController<T> {
    private final Map<String, AnimationBuilder> clips = new HashMap<>();
    private AnimationBuilder triggered;
    private boolean pending;

    public ClipController(T actor, String name, float transition, IAnimationPredicate<T> predicate) {
        super(actor, name, transition, predicate);
    }

    public ClipController<T> triggerableAnim(String key, AnimationBuilder clip) {
        clips.put(key, clip);
        return this;
    }

    public boolean tryTriggerAnimation(String key) {
        AnimationBuilder clip = clips.get(key);
        if (clip == null) return false;
        triggered = clip;
        pending = true;
        return true;
    }

    public boolean matches(AnimationBuilder clip) {
        return triggered != null && triggered.getRawAnimationList().equals(clip.getRawAnimationList());
    }

    public void stopClip(String key) {
        if (key.isEmpty() || triggered == clips.get(key)) stopTriggeredAnimation();
    }
    public void stopTriggeredAnimation() {
        triggered = null;
        pending = false;
        markNeedsReload();
    }

    public boolean isPlayingTriggeredAnimation() {
        return triggered != null && (pending || getAnimationState() != AnimationState.Stopped);
    }

    @Override protected PlayState testAnimationPredicate(AnimationEvent<T> event) {
        if (pending) {
            markNeedsReload();
            setAnimation(triggered);
            pending = false;
            return PlayState.CONTINUE;
        }
        if (isPlayingTriggeredAnimation()) return PlayState.CONTINUE;
        triggered = null;
        return super.testAnimationPredicate(event);
    }

    public static PlayState play(AnimationEvent<?> event, AnimationBuilder clip) {
        event.getController().setAnimation(clip);
        return PlayState.CONTINUE;
    }

    public static <E> E extra(AnimationEvent<?> event, Class<E> type) {
        for (Object value : event.getExtraData()) if (type.isInstance(value)) return type.cast(value);
        return null;
    }
}

package com.hp.thermalshockreforged.animation;

import java.util.HashMap;
import java.util.Map;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

public class ItemAnimations extends AnimationFactory {
    protected final Map<Long, AnimationData> managers = new HashMap<>();

    public ItemAnimations(IAnimatable item) { super(item); }

    @Override public synchronized AnimationData getOrCreateAnimationData(int id) {
        return managers.computeIfAbsent((long) id, key -> {
            AnimationData data = new AnimationData();
            animatable.registerControllers(data);
            return data;
        });
    }
}

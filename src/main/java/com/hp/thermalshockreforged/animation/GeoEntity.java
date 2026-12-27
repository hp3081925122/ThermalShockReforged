package com.hp.thermalshockreforged.animation;

import net.minecraft.world.entity.Entity;
import software.bernie.geckolib3.core.IAnimatable;

public interface GeoEntity extends IAnimatable {
    default void stopTriggeredAnim(String controller, String clip) {
        Entity actor = (Entity) this;
        AnimationSync.trigger(actor, this, actor.getId(), controller, "!" + (clip == null ? "" : clip));
    }
    default void triggerAnim(String controller, String clip) {
        Entity actor = (Entity) this;
        AnimationSync.trigger(actor, this, actor.getId(), controller, clip);
    }
}

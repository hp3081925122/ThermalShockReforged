package com.hp.thermalshockreforged.backport;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.EntityEvent;

public final class EntityTickEvent {
    public static final class Post extends EntityEvent {
        public Post(Entity entity) { super(entity); }
    }
}

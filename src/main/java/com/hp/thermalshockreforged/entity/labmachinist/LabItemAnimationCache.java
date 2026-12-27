package com.hp.thermalshockreforged.entity.labmachinist;

import com.hp.thermalshockreforged.animation.ItemAnimations;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.manager.AnimationData;

import java.util.*;

final class LabItemAnimationCache extends ItemAnimations {
    private final Map<Long, Long> accessed = new HashMap<>();
    private long lastPruned;
    LabItemAnimationCache(IAnimatable item) { super(item); }
    @Override public synchronized AnimationData getOrCreateAnimationData(int id) { accessed.put((long) id, System.nanoTime()); return super.getOrCreateAnimationData(id); }
    synchronized void prune() {
        long now = System.nanoTime(); if (now - lastPruned < 1_000_000_000L) return; lastPruned = now;
        var entries = accessed.entrySet().iterator(); while (entries.hasNext()) { var entry = entries.next(); if (now - entry.getValue() > 30_000_000_000L) { managers.remove(entry.getKey().longValue()); entries.remove(); } }
    }
    synchronized void clear() { accessed.clear(); managers.clear(); }
}

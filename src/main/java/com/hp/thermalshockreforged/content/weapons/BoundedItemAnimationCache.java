package com.hp.thermalshockreforged.content.weapons;

import com.hp.thermalshockreforged.animation.ItemAnimations;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.manager.AnimationData;

import java.util.HashMap;
import java.util.Map;

final class BoundedItemAnimationCache extends ItemAnimations {
    private final Map<Long, Long> lastAccess = new HashMap<>();
    private long lastPruned;

    BoundedItemAnimationCache(IAnimatable item) { super(item); }

    @Override
    public synchronized AnimationData getOrCreateAnimationData(int id) {
        lastAccess.put((long) id, System.nanoTime());
        return super.getOrCreateAnimationData(id);
    }

    synchronized void prune() {
        long now = System.nanoTime();
        if (now - lastPruned < 1_000_000_000L) return;
        lastPruned = now;
        var entries = lastAccess.entrySet().iterator();
        while (entries.hasNext()) {
            var entry = entries.next();
            if (now - entry.getValue() > 30_000_000_000L) {
                managers.remove(entry.getKey().longValue());
                entries.remove();
            }
        }
    }

    synchronized void clear() { lastAccess.clear(); managers.clear(); }
}

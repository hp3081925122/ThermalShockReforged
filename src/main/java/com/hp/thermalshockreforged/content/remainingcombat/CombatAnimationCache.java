package com.hp.thermalshockreforged.content.remainingcombat;

import com.hp.thermalshockreforged.animation.ItemAnimations;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.manager.AnimationData;

import java.util.HashMap;
import java.util.Map;

final class CombatAnimationCache extends ItemAnimations {
    private final Map<Long, Long> lastAccess = new HashMap<>();
    private long lastPruned;
    CombatAnimationCache(IAnimatable item) { super(item); }
    @Override public synchronized AnimationData getOrCreateAnimationData(int id) {
        lastAccess.put((long) id, System.nanoTime());
        return super.getOrCreateAnimationData(id);
    }
    synchronized void prune() {
        long now = System.nanoTime();
        if (now - lastPruned < 1_000_000_000L) return;
        lastPruned = now;
        var iterator = lastAccess.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            if (now - entry.getValue() > 30_000_000_000L) { managers.remove(entry.getKey().longValue()); iterator.remove(); }
        }
    }
    synchronized void clear() { lastAccess.clear(); managers.clear(); }
}

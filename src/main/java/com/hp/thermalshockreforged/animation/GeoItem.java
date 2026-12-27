package com.hp.thermalshockreforged.animation;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.util.GeckoLibUtil;

public interface GeoItem extends IAnimatable {
    static long getId(ItemStack stack) {
        return GeckoLibUtil.stackHasIDTag(stack) ? GeckoLibUtil.getIDFromStack(stack) : Long.MAX_VALUE;
    }
    static long getOrAssignId(ItemStack stack, ServerLevel level) {
        return GeckoLibUtil.guaranteeIDForStack(stack, level);
    }
    default void triggerAnim(Entity owner, long id, String controller, String clip) {
        AnimationSync.trigger(owner, this, (int) id, controller, clip);
    }
}

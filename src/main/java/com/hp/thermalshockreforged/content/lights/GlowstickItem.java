package com.hp.thermalshockreforged.content.lights;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

public final class GlowstickItem extends BlockItem implements GeoItem {
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    public GlowstickItem(Block block, Properties properties) { super(block, properties); }
    @Override public void registerControllers(AnimationData registrar) {
        registrar.addAnimationController(new ClipController<>(this, "controller", 0, state -> PlayState.CONTINUE));
    }
    @Override public AnimationFactory getFactory() { return animations; }
}

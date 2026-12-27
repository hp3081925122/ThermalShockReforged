package com.hp.thermalshockreforged.content.growth;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

public final class GelBulbItem extends BlockItem implements GeoItem {
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    public GelBulbItem(Block block) { super(block, new Properties()); }
    @Override public void registerControllers(AnimationData registrar) {
        registrar.addAnimationController(new ClipController<>(this, "controller", 0, state -> ClipController.play(state, new AnimationBuilder().loop("0"))));
    }
    @Override public AnimationFactory getFactory() { return animations; }
}

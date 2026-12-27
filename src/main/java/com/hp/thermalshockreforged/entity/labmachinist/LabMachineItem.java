package com.hp.thermalshockreforged.entity.labmachinist;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

public final class LabMachineItem extends BlockItem implements GeoItem {
    public final boolean wallbore;
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    public LabMachineItem(Block block, boolean wallbore) { super(block, new Properties()); this.wallbore = wallbore; }
    @Override public void registerControllers(AnimationData controllers) { controllers.addAnimationController(new ClipController<>(this, "controller", 0, state -> PlayState.CONTINUE)); }
    @Override public AnimationFactory getFactory() { return animations; }
}

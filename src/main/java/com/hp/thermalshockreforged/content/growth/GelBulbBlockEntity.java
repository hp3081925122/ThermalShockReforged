package com.hp.thermalshockreforged.content.growth;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.content.farming.FarmInventoryBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class GelBulbBlockEntity extends FarmInventoryBlockEntity implements IAnimatable {
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private String previousAnimation = "0";
    public GelBulbBlockEntity(BlockPos pos, BlockState state) {
        super(GrowthContent.GEL_ENTITY.get(), pos, state);
    }
    @Override
    public void registerControllers(AnimationData controllers) {
        controllers.addAnimationController(new ClipController<>(this, "controller", 0, state -> getBlockState().getValue(GelBulbBlock.ANIMATION) == 0 ? ClipController.play(state, new AnimationBuilder().loop("0")) : PlayState.STOP));
        controllers.addAnimationController(new ClipController<>(this, "procedurecontroller", 0, state -> {
            String requested = Integer.toString(getBlockState().getValue(GelBulbBlock.ANIMATION));
            if ((!requested.equals("0") && state.getController().getAnimationState() == software.bernie.geckolib3.core.AnimationState.Stopped)
                    || (!requested.equals(previousAnimation) && !requested.equals("0"))) {
                if (!requested.equals(previousAnimation)) state.getController().markNeedsReload();
                state.getController().setAnimation(new AnimationBuilder().playOnce(requested));
                if (state.getController().getAnimationState() == software.bernie.geckolib3.core.AnimationState.Stopped) {
                    if (level != null) level.setBlock(worldPosition, getBlockState().setValue(GelBulbBlock.ANIMATION, 0), 3);
                    state.getController().markNeedsReload();
                }
            } else if (requested.equals("0")) {
                previousAnimation = "0";
                return PlayState.STOP;
            }
            previousAnimation = requested;
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimationFactory getFactory() { return animations; }
}

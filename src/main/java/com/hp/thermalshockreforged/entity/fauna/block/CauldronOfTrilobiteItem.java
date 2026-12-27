package com.hp.thermalshockreforged.entity.fauna.block;

import com.hp.thermalshockreforged.animation.GeoItem;
import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

public final class CauldronOfTrilobiteItem extends BlockItem implements GeoItem {
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);

    public CauldronOfTrilobiteItem(Block block, Properties properties) { super(block, properties); }

    @Override
    public void registerControllers(AnimationData controllers) {
        controllers.addAnimationController(new ClipController<>(this, "controller", 0, state -> PlayState.CONTINUE));
    }

    @Override
    public AnimationFactory getFactory() { return animations; }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("item.thermal_shock_reforged.cauldron_of_trilobite.description_0"));
    }
}

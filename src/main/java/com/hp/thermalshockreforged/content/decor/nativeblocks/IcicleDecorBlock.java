package com.hp.thermalshockreforged.content.decor.nativeblocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.content.MaterialContent;
import com.hp.thermalshockreforged.content.utility.UtilityContent;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;

class IcicleDecorBlock extends NativeDecorBlock {
    IcicleDecorBlock(boolean glitter) {
        super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.ICE).sound(SoundType.GLASS).strength(0.1F, 0).lightLevel(state -> glitter ? 15 : 0)
                .requiresCorrectToolForDrops().noCollission().noOcclusion().isRedstoneConductor((state, level, pos) -> false),
                new Traits(0, true, true, false, 0, 0, false, false), Shapes.block());
    }
    private void checkAttachment(Level level, BlockPos pos) {
        if (!level.isClientSide && level.getBlockState(pos).is(this) && level.getBlockState(pos.above()).is(Blocks.AIR)) {
            BlockState current = level.getBlockState(pos);
            if (level.destroyBlock(pos, false) && !level.getBlockState(pos).is(this)) Block.dropResources(current, level, pos, null);
        }
    }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving); checkAttachment(level, pos);
    }
    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block source, BlockPos from, boolean moving) {
        super.neighborChanged(state, level, pos, source, from, moving); checkAttachment(level, pos);
    }
    @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (!level.isClientSide && !(entity instanceof ItemEntity) && !(entity instanceof ExperienceOrb) && level.getBlockState(pos).is(this) && level.destroyBlock(pos, false)) entity.hurt(net.minecraft.world.damagesource.DamageSource.STALAGMITE, 1);
    }
    static final class Plain extends IcicleDecorBlock {
        static final IntegerProperty VARIANT = IntegerProperty.create("blockstate", 0, 2);
        Plain() { super(false); registerDefaultState(defaultBlockState().setValue(VARIANT, 0)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { super.createBlockStateDefinition(builder); builder.add(VARIANT); }
        private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!level.isClientSide) {
                boolean changed = false;
                if (stack.is(UtilityContent.CHISEL.get())) { level.setBlock(pos, state.cycle(VARIANT), 3); changed = true; }
                else if (stack.is(Items.GOLD_NUGGET) && state.getValue(VARIANT) == 0) { if (!player.getAbilities().instabuild) stack.shrink(1); level.setBlock(pos, NativeDecorContent.GLITTERDROP_ICICLE.get().defaultBlockState(), 3); changed = true; }
                if (changed) {
                    level.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 1, 2);
                    level.levelEvent(2001, pos, Block.getId(MaterialContent.blocks().get("permafrost").get().defaultBlockState()));
                }
            }
            return InteractionResult.SUCCESS;
        }
        @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result != InteractionResult.PASS) return result;
        return hand == InteractionHand.MAIN_HAND ? useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
    }

    private InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) { return InteractionResult.SUCCESS; }
    }
}

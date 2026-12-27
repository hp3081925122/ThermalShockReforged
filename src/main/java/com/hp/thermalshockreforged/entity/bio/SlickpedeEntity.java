package com.hp.thermalshockreforged.entity.bio;

import com.hp.thermalshockreforged.content.bio.BioContent;
import com.hp.thermalshockreforged.entity.base.AnimatedPathfinderEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class SlickpedeEntity extends AnimatedPathfinderEntity {
    public SlickpedeEntity(EntityType<? extends SlickpedeEntity> type, Level level) {
        super(type, level, "slickpede", 3);
        setPersistenceRequired();
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(1, new TemptGoal(this, 1, Ingredient.of(Items.BONE), false));
        goalSelector.addGoal(2, new TemptGoal(this, 1, Ingredient.of(Blocks.BONE_BLOCK.asItem()), false));
        goalSelector.addGoal(3, new FollowMobGoal(this, 1, 10, 5));
        goalSelector.addGoal(4, new RandomStrollGoal(this, 1));
        goalSelector.addGoal(5, new PanicGoal(this, 1.2));
        goalSelector.addGoal(6, new FloatGoal(this));
    }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.SPIDER_STEP, .15F, 1); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GENERIC_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GENERIC_DEATH; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public void tick() {
        super.tick();
        if (!isAlive() || !(getLevel() instanceof ServerLevel server)) return;
        BlockPos pos = blockPosition();
        if (server.isEmptyBlock(pos) && server.getBlockState(pos.below()).canOcclude()
                && server.setBlock(pos, BioContent.TRAIL.get().defaultBlockState(), 3)) {
            server.playSound(null, pos.below(), SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, .7F, 3);
        }
    }
}

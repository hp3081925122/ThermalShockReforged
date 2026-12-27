package com.hp.thermalshockreforged.content.weatherutility;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.content.decor.nativeblocks.NativeDecorContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MaterialColor;

public final class RainDrumBlock extends Block {
    public RainDrumBlock() { super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.COLOR_PURPLE).sound(SoundType.METAL).strength(.5F, 12).requiresCorrectToolForDrops()); }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }
    @Override public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, Direction side) { return true; }
    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, neighbor, fromPos, moving);
        if (level.getBestNeighborSignal(pos) > 0) rainNote(level, pos);
    }
    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) { super.animateTick(state, level, pos, random); rainNote(level, pos); }
    private void rainNote(Level level, BlockPos pos) {
        if (!level.getLevelData().isRaining() || !level.isEmptyBlock(pos.above())) return;
        boolean angry = level.getBlockState(pos.below()).is(NativeDecorContent.THERMITE.get());
        var sound = Registry.SOUND_EVENT.get(WeatherUtilityContent.id(angry ? "angry_rain_drum_random" : "rain_drum_random"));
        if (level.isClientSide) level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), sound, SoundSource.BLOCKS, 1, 1, false);
        else level.playSound(null, pos, sound, SoundSource.BLOCKS, 1, 1);
        level.addParticle(ParticleTypes.NOTE, pos.getX() + .5, pos.getY() + 1.5, pos.getZ() + .5, 0, 1, 0);
    }
    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity entity, ItemStack stack) {
        super.setPlacedBy(level, pos, state, entity, stack);
        if (entity instanceof ServerPlayer player && level.getBlockState(pos.below()).is(NativeDecorContent.THERMITE.get())) WeatherUtilityContent.award(player, "rain_drum_get");
    }
}

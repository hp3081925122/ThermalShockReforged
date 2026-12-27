package com.hp.thermalshockreforged.content.bio;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MaterialColor;

final class ConstructorBlock extends Block {
    private final boolean flytrap;
    ConstructorBlock(boolean flytrap) { super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.COLOR_PURPLE).sound(SoundType.GLASS).strength(1, 10)); this.flytrap = flytrap; }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving) {
        super.onPlace(state, level, pos, previous, moving);
        if (previous.is(this) || !(level instanceof ServerLevel server) || !level.getBlockState(pos).is(this) || !server.removeBlock(pos, false)) return;
        if (flytrap) com.hp.thermalshockreforged.entity.bio.BioMobs.FLYTRAP.get().spawn(server, null, null, null, pos, MobSpawnType.MOB_SUMMONED, false, false);
        else com.hp.thermalshockreforged.entity.bio.BioMobs.HAVENLING.get().spawn(server, null, null, null, pos, MobSpawnType.MOB_SUMMONED, false, false);
        server.sendParticles(ParticleTypes.POOF, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 20, 0.5, 0.5, 0.5, 0);
        if (flytrap) {
            server.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1, 2);
            return;
        }
        server.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1, 2);
        server.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 1, 2);
    }
}

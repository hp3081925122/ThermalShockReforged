package com.hp.thermalshockreforged.entity.teslareed;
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
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.MaterialColor;

public final class TeslaReedSeedBlock extends Block {
    public TeslaReedSeedBlock() { super(BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.PLANT).sound(SoundType.GLASS).strength(1, 10)); }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!(level instanceof ServerLevel server) || oldState.is(this) || !level.getBlockState(pos).is(this)) return;
        if (!level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3) || level.getBlockState(pos).is(this)) {
            com.hp.thermalshockreforged.ThermalShockReforged.LOGGER.debug("Tesla reed seed consumption rejected: position={}, dimension={}", pos, server.dimension().location());
            return;
        }
        var plant = TeslaReedContent.TESLA_REED.get().spawn(server, null, null, null, pos, MobSpawnType.MOB_SUMMONED, false, false);
        if (plant == null || server.getEntity(plant.getUUID()) != plant) { if (plant != null) plant.discard(); Block.dropResources(state, server, pos); return; }
        server.sendParticles(ParticleTypes.POOF, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 20, .5, .5, .5, 0);
        server.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1, 2);
    }
}

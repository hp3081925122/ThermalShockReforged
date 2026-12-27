package com.hp.thermalshockreforged.content.decor.nativeblocks;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.sanctum.SanctumContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.*;

public final class TrappedArchiveCubeBlock extends NativeDecorBlock {
    public TrappedArchiveCubeBlock() {
        super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.BASEDRUM, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.WARPED_WART_BLOCK).sound(SoundType.ANCIENT_DEBRIS).strength(1, 0).lightLevel(state -> 15).requiresCorrectToolForDrops(), new Traits(15, false, false, false, 2, 0, false, false), null);
    }
    @Override public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean harvest, FluidState fluid) {
        boolean removed = super.onDestroyedByPlayer(state, level, pos, player, harvest, fluid);
        if (!removed || !(level instanceof ServerLevel server)) return removed;
        for (int y = -3; y <= 3; y++) for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            BlockPos current = pos.offset(x, y, z);
            BlockState found = server.getBlockState(current);
            if (found.is(this)) server.setBlock(current, Blocks.AIR.defaultBlockState(), 3);
            else if (found.is(NativeDecorContent.KILOLYTE_SPAWNER.get()) && server.setBlock(current, Blocks.AIR.defaultBlockState(), 3)) {
                server.sendParticles(SanctumContent.TURQ_EXPLODE.get(), current.getX(), current.getY(), current.getZ(), 1, 0, 0, 0, 0);
                var kilolyte = SanctumContent.KILOLYTE.get().spawn(server, null, null, null, current, MobSpawnType.MOB_SUMMONED, false, false);
                if (kilolyte != null) kilolyte.setYRot(server.random.nextFloat() * 360);
                server.playSound(null, pos, Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "surge_pylon_breaks")), SoundSource.BLOCKS, 1, -3);
            }
        }
        return removed;
    }
}

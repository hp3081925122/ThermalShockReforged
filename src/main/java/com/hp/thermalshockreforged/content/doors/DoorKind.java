package com.hp.thermalshockreforged.content.doors;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public enum DoorKind {
    MAW("maw_door", "mawdoor"),
    BUNKER("bunker_door", "bunker_door");

    public final String id;
    public final String asset;
    private final VoxelShape[] closed = new VoxelShape[4];
    private final VoxelShape[] open = new VoxelShape[4];

    DoorKind(String id, String asset) {
        this.id = id;
        this.asset = asset;
        if (id.equals("maw_door")) {
            VoxelShape northSouth = Block.box(-16, 0, 0, 32, 80, 16);
            VoxelShape eastWest = Block.box(0, 0, -16, 16, 80, 32);
            VoxelShape openNorthSouth = Shapes.or(Block.box(-16, 0, 0, 32, 1, 16),
                    Block.box(-16, 0, 0, -14, 80, 16), Block.box(30, 0, 0, 32, 80, 16));
            VoxelShape openEastWest = Shapes.or(Block.box(0, 0, -16, 16, 1, 32),
                    Block.box(0, 0, -16, 16, 80, -14), Block.box(0, 0, 30, 16, 80, 32));
            closed[0] = northSouth; closed[1] = eastWest; closed[2] = northSouth; closed[3] = eastWest;
            open[0] = openNorthSouth; open[1] = openEastWest; open[2] = openNorthSouth; open[3] = openEastWest;
        } else {
            closed[0] = Block.box(-48, 0, 0, 16, 48, 16);
            closed[1] = Block.box(0, 0, -48, 16, 48, 16);
            closed[2] = Block.box(0, 0, 0, 64, 48, 16);
            closed[3] = Block.box(0, 0, 0, 16, 48, 64);
            open[0] = Shapes.or(Block.box(-48, 0, 0, 16, 1, 16), Block.box(15, 0, 0, 16, 48, 16));
            open[1] = Shapes.or(Block.box(0, 0, -48, 16, 1, 16), Block.box(0, 0, 15, 16, 48, 16));
            open[2] = Shapes.or(Block.box(0, 0, 0, 64, 1, 16), Block.box(0, 0, 0, 1, 48, 16));
            open[3] = Shapes.or(Block.box(0, 0, 0, 16, 1, 64), Block.box(0, 0, 0, 16, 48, 1));
        }
    }

    VoxelShape shape(net.minecraft.core.Direction direction, boolean opened) {
        int index = switch (direction) { case EAST -> 1; case SOUTH -> 2; case WEST -> 3; default -> 0; };
        return opened ? open[index] : closed[index];
    }

    VoxelShape cellShape(net.minecraft.core.Direction direction, boolean opened, net.minecraft.core.BlockPos offset) {
        if (this != MAW) return shape(direction, opened);
        if (!opened) return Shapes.block();
        if (offset.getY() == 0) return Shapes.block();
        if (direction == net.minecraft.core.Direction.NORTH || direction == net.minecraft.core.Direction.SOUTH) {
            if (offset.getX() == -1) return Block.box(14, 0, 0, 16, 16, 16);
            if (offset.getX() == 1) return Block.box(0, 0, 0, 2, 16, 16);
        } else {
            if (offset.getZ() == -1) return Block.box(0, 0, 14, 16, 16, 16);
            if (offset.getZ() == 1) return Block.box(0, 0, 0, 16, 16, 2);
        }
        return Shapes.empty();
    }

    BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.BLOCK, false, false, false, false, false)).color(this == MAW ? MaterialColor.TERRACOTTA_PINK : MaterialColor.DEEPSLATE)
                .sound(this == MAW ? SoundType.WOOD : SoundType.METAL).strength(-1, 3600000)
                .noOcclusion().isRedstoneConductor((state, level, pos) -> false);
    }
}

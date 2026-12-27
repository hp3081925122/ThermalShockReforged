package com.hp.thermalshockreforged.world;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class HangingCanopy extends FoliagePlacer {
    private static final Codec<Float> CHANCE = Codec.floatRange(0, 1);
    private static final Codec<HangingCanopy> CODEC = RecordCodecBuilder.create(b -> foliagePlacerParts(b).and(b.group(
            IntProvider.codec(4, 16).fieldOf("height").forGetter(t -> t.height),
            CHANCE.fieldOf("wide_bottom_layer_hole_chance").forGetter(t -> t.edgeGap),
            CHANCE.fieldOf("corner_hole_chance").forGetter(t -> t.cornerGap),
            CHANCE.fieldOf("hanging_leaves_chance").forGetter(t -> t.hanging),
            CHANCE.fieldOf("hanging_leaves_extension_chance").forGetter(t -> t.extension)
    )).apply(b, HangingCanopy::new));
    public static final DeferredRegister<FoliagePlacerType<?>> TYPES =
            DeferredRegister.create(Registry.FOLIAGE_PLACER_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final RegistryObject<FoliagePlacerType<HangingCanopy>> TYPE =
            TYPES.register("cherry_foliage_placer", () -> new FoliagePlacerType<>(CODEC));
    private final IntProvider height;
    private final float edgeGap, cornerGap, hanging, extension;

    private HangingCanopy(IntProvider radius, IntProvider offset, IntProvider height, float edgeGap, float cornerGap,
                          float hanging, float extension) {
        super(radius, offset);
        this.height = height;
        this.edgeGap = edgeGap;
        this.cornerGap = cornerGap;
        this.hanging = hanging;
        this.extension = extension;
    }

    // 同一棵树的各个枝头共享放置记录，避免把邻树或自然地形当成悬垂叶的起点。
    public static final class Leaves implements BiConsumer<BlockPos, BlockState> {
        private int writes;
        private final LongOpenHashSet placed = new LongOpenHashSet();
        private final BiConsumer<BlockPos, BlockState> target;
        public Leaves(BiConsumer<BlockPos, BlockState> target) { this.target = target; }
        @Override public void accept(BlockPos pos, BlockState state) {
            writes++;
            placed.add(pos.asLong());
            target.accept(pos, state);
        }
    }

    @Override protected FoliagePlacerType<?> type() { return TYPE.get(); }

    @Override public int foliageHeight(RandomSource random, int trunkHeight, TreeConfiguration config) {
        return height.sample(random);
    }

    @Override protected void createFoliage(LevelSimulatedReader world, BiConsumer<BlockPos, BlockState> set,
            RandomSource random, TreeConfiguration tree, int trunkHeight, FoliageAttachment attachment,
            int layers, int radius, int offset) {
        Leaves leaves = set instanceof Leaves tracked ? tracked : new Leaves(set);
        BlockPos center = attachment.pos().above(offset);
        boolean wide = attachment.doubleTrunk();
        int span = radius + attachment.radiusOffset() - 1;
        for (int y = layers - 3; y >= -2; y--) {
            int width = y == -2 ? span - 1 : span - Math.max(0, y - layers + 5);
            placeLeavesRow(world, leaves, random, tree, center, width, y, wide);
            if (y < 0) hang(world, leaves, random, tree, center, width, y, wide);
        }
    }

    private void hang(LevelSimulatedReader world, Leaves leaves, RandomSource random, TreeConfiguration tree,
                      BlockPos center, int width, int y, boolean wide) {
        int max = wide ? width + 1 : width;
        BlockPos origin = center.below();
        var cursor = new BlockPos.MutableBlockPos();
        for (Direction along : Direction.Plane.HORIZONTAL) {
            Direction side = along.getClockWise();
            int edge = side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? max : width;
            cursor.setWithOffset(center, 0, y, 0).move(side, edge).move(along, -width);
            for (int i = -width; i < max; i++, cursor.move(along)) {
                if (!leaves.placed.contains(cursor.asLong())) continue;
                cursor.move(Direction.DOWN);
                if (cursor.distManhattan(origin) < 7 && random.nextFloat() <= hanging) {
                    int before = leaves.writes;
                    tryPlaceLeaf(world, leaves, random, tree, cursor);
                    if (leaves.writes != before) {
                        cursor.move(Direction.DOWN);
                        if (cursor.distManhattan(origin) < 7 && random.nextFloat() <= extension)
                            tryPlaceLeaf(world, leaves, random, tree, cursor);
                        cursor.move(Direction.UP);
                    }
                }
                cursor.move(Direction.UP);
            }
        }
    }

    @Override protected boolean shouldSkipLocation(RandomSource random, int x, int y, int z, int width, boolean wide) {
        if (y == -1 && (x == width || z == width) && random.nextFloat() < edgeGap) return true;
        boolean corner = x == width && z == width;
        if (width <= 2) return corner && random.nextFloat() < cornerGap;
        return corner || x + z > width * 2 - 2 && random.nextFloat() < cornerGap;
    }
}

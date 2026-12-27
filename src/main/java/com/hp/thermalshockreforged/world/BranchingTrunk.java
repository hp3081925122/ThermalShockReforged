package com.hp.thermalshockreforged.world;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class BranchingTrunk extends TrunkPlacer {
    private static final Codec<UniformInt> START = IntProvider.codec(-16, 0).comapFlatMap(
            value -> value instanceof UniformInt range && range.getMaxValue() > range.getMinValue()
                    ? DataResult.success(range) : DataResult.error("Expected two or more distinct branch start levels"),
            value -> value);
    private static final Codec<BranchingTrunk> CODEC = RecordCodecBuilder.create(b -> trunkPlacerParts(b).and(b.group(
            IntProvider.codec(1, 3).fieldOf("branch_count").forGetter(t -> t.branches),
            IntProvider.codec(2, 16).fieldOf("branch_horizontal_length").forGetter(t -> t.length),
            START.fieldOf("branch_start_offset_from_top").forGetter(t -> t.start),
            IntProvider.codec(-16, 16).fieldOf("branch_end_offset_from_top").forGetter(t -> t.end)
    )).apply(b, BranchingTrunk::new));
    public static final DeferredRegister<TrunkPlacerType<?>> TYPES =
            DeferredRegister.create(Registry.TRUNK_PLACER_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final RegistryObject<TrunkPlacerType<BranchingTrunk>> TYPE =
            TYPES.register("cherry_trunk_placer", () -> new TrunkPlacerType<>(CODEC));
    private final IntProvider branches, length, end;
    private final UniformInt start, alternate;

    private BranchingTrunk(int base, int spread, int extra, IntProvider branches, IntProvider length,
                           UniformInt start, IntProvider end) {
        super(base, spread, extra);
        this.branches = branches;
        this.length = length;
        this.start = start;
        this.end = end;
        this.alternate = UniformInt.of(start.getMinValue(), start.getMaxValue() - 1);
    }

    @Override protected TrunkPlacerType<?> type() { return TYPE.get(); }

    @Override public List<FoliageAttachment> placeTrunk(LevelSimulatedReader world, BiConsumer<BlockPos, BlockState> set,
            RandomSource random, int height, BlockPos root, TreeConfiguration tree) {
        setDirtAt(world, set, random, root.below(), tree);
        // 第二个分枝从余下的高度中抽取，避免两个枝条从同一层伸出。
        int first = Math.max(0, height - 1 + start.sample(random));
        int second = Math.max(0, height - 1 + alternate.sample(random));
        if (second >= first) second++;
        int count = branches.sample(random);
        int logs = switch (count) {
            case 3 -> height;
            case 2 -> Math.max(first, second) + 1;
            default -> first + 1;
        };
        for (int y = 0; y < logs; y++) placeLog(world, set, random, root.above(y), tree);
        var crowns = new ArrayList<FoliageAttachment>(count);
        if (count == 3) crowns.add(new FoliageAttachment(root.above(logs), 0, false));
        var direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        crowns.add(branch(world, set, random, tree, root, direction, height, first, logs));
        if (count >= 2) crowns.add(branch(world, set, random, tree, root, direction.getOpposite(), height, second, logs));
        return crowns;
    }

    private FoliageAttachment branch(LevelSimulatedReader world, BiConsumer<BlockPos, BlockState> set, RandomSource random,
            TreeConfiguration tree, BlockPos root, Direction side, int height, int from, int logs) {
        int to = height - 1 + end.sample(random);
        boolean extend = from < logs - 1 || to < from;
        int distance = length.sample(random) + (extend ? 1 : 0);
        BlockPos tip = root.relative(side, distance).above(to);
        var cursor = root.above(from).mutable();
        Function<BlockState, BlockState> horizontal = state -> state.hasProperty(RotatedPillarBlock.AXIS)
                ? state.setValue(RotatedPillarBlock.AXIS, side.getAxis()) : state;
        for (int step = 0; step < (extend ? 2 : 1); step++)
            placeLog(world, set, random, cursor.move(side), tree, horizontal);
        Direction vertical = to > from ? Direction.UP : Direction.DOWN;
        // 按剩余纵向距离在整条路径中的占比判定下一段的方向。
        for (int left = cursor.distManhattan(tip); left > 0; left--) {
            boolean rise = random.nextFloat() < Math.abs(tip.getY() - cursor.getY()) / (float)left;
            cursor.move(rise ? vertical : side);
            placeLog(world, set, random, cursor, tree, rise ? Function.identity() : horizontal);
        }
        return new FoliageAttachment(tip.above(), 0, false);
    }
}

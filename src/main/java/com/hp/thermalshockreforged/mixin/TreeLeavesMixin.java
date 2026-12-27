package com.hp.thermalshockreforged.mixin;

import com.hp.thermalshockreforged.world.HangingCanopy;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(TreeFeature.class)
abstract class TreeLeavesMixin {
    // 旧版树叶回调只有写入接口，在生成单棵垂叶树时增加本次放置的坐标记录。
    @ModifyArg(method = "place", index = 5, at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/level/levelgen/feature/TreeFeature;doPlace(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Lnet/minecraft/world/level/levelgen/feature/configurations/TreeConfiguration;)Z"))
    private BiConsumer<BlockPos, BlockState> thermalShockReforged$trackLeaves(WorldGenLevel level, RandomSource random,
            BlockPos pos, BiConsumer<BlockPos, BlockState> roots, BiConsumer<BlockPos, BlockState> logs,
            BiConsumer<BlockPos, BlockState> leaves, TreeConfiguration tree) {
        return tree.foliagePlacer instanceof HangingCanopy ? new HangingCanopy.Leaves(leaves) : leaves;
    }
}

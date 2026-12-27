package com.hp.thermalshockreforged.mixin;

import com.hp.thermalshockreforged.backport.SpawnHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Monster.class)
abstract class TrialMonsterSpawnMixin {
    // 1.19.2 尚无独立的试炼生成原因。仅跳过试炼调用中的通用黑暗判定，保留生物特有条件和笼子配置的亮度范围。
    @Inject(method = "checkMonsterSpawnRules", at = @At("HEAD"), cancellable = true)
    private static void thermalShockReforged$trialLight(EntityType<? extends Monster> type, ServerLevelAccessor level,
                                                       MobSpawnType reason, BlockPos pos, RandomSource random,
                                                       CallbackInfoReturnable<Boolean> callback) {
        if (SpawnHooks.isTrial(reason))
            callback.setReturnValue(Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random));
    }
}

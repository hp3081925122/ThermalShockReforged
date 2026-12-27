package com.hp.thermalshockreforged.backport;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.event.ForgeEventFactory;

public final class SpawnHooks {
    private static final ThreadLocal<Boolean> TRIAL = new ThreadLocal<>();

    // 仅限本次放置检查；普通刷怪笼仍遵循原有的亮度、天气和地面条件。
    public static boolean isTrial(MobSpawnType reason) {
        return reason == MobSpawnType.SPAWNER && Boolean.TRUE.equals(TRIAL.get());
    }

    public static boolean checkTrialPlacement(EntityType<?> type, ServerLevelAccessor level, net.minecraft.core.BlockPos pos) {
        Boolean previous = TRIAL.get();
        TRIAL.set(true);
        try {
            return SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.SPAWNER, pos, level.getRandom());
        } finally {
            if (previous == null) TRIAL.remove();
            else TRIAL.set(previous);
        }
    }

    public static void initialize(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group) {
        if (!ForgeEventFactory.doSpecialSpawn(mob, level, (float)mob.getX(), (float)mob.getY(), (float)mob.getZ(), null, reason) && !mob.isRemoved()) {
            mob.finalizeSpawn(level, difficulty, reason, group, null);
        }
    }
}

package com.hp.thermalshockreforged.entity.drops;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.ice.IceContent;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

public final class IceMobDrops {
    private static final TagKey<EntityType<?>> ICE = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(ThermalShockReforged.MOD_ID, "ice"));

    private IceMobDrops() { }

    public static void death(LivingDeathEvent event) {
        var entity = event.getEntity();
        if (!(entity.getLevel() instanceof ServerLevel level) || !level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) return;
        var type = entity.getType();
        if (type != IceContent.FROSTILYTE_CRYOMANCER.get() || !type.is(ICE) || entity.getRandom().nextDouble() >= 0.7) return;
        var drone = IceContent.ICIDRONE.get().spawn(level, null, null, null, new BlockPos(entity.position()), MobSpawnType.MOB_SUMMONED, false, false);
        if (drone != null) drone.setDeltaMovement(0, 0.05, 0);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, entity.getX(), entity.getY(), entity.getZ(), 12, 1, 1, 1, 0.5);
        level.playSound(null, entity.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.NEUTRAL, 0.4F, 4);
    }
}

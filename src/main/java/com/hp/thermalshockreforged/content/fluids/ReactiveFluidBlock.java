package com.hp.thermalshockreforged.content.fluids;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.status.StatusContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

public final class ReactiveFluidBlock extends LiquidBlock {
    private static final ResourceLocation GRAVEYARD = new ResourceLocation(ThermalShockReforged.MOD_ID, "graveyard");
    private final boolean springelatin;

    ReactiveFluidBlock(java.util.function.Supplier<? extends FlowingFluid> fluid, boolean springelatin, Properties properties) {
        super(fluid, properties);
        this.springelatin = springelatin;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (springelatin) {
            entity.setDeltaMovement(0, 0.55, 0);
            entity.hasImpulse = true;
        } else if (!level.isClientSide && entity instanceof LivingEntity living
                && !(living instanceof Player player && (player.isCreative() || player.isSpectator()))) {
            living.addEffect(new MobEffectInstance(StatusContent.INFECTED.get(), 100, 1));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (!springelatin && random.nextDouble() < 0.01 && level.isEmptyBlock(pos.above()) && level.getBiome(pos).is(GRAVEYARD)) {
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0, 0.1, 0);
        }
    }
}

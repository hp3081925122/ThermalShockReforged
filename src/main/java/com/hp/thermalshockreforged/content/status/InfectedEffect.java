package com.hp.thermalshockreforged.content.status;

import java.util.Set;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.*;
import com.hp.thermalshockreforged.content.terrain.TerrainContent;

final class InfectedEffect extends MobEffect {
    InfectedEffect() { super(MobEffectCategory.HARMFUL, 0xFF0000); }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) { return true; }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.getRandom().nextDouble() < 0.005) {
            entity.hurt(net.minecraft.world.damagesource.DamageSource.GENERIC, 1.0F);
            entity.makeStuckInBlock(Blocks.AIR.defaultBlockState(), new Vec3(0.25, 0.05, 0.25));
            entity.getLevel().levelEvent(2001, new net.minecraft.core.BlockPos(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ()), Block.getId(TerrainContent.VEINROOT.get().defaultBlockState()));
        }
        return;
    }

    @Override
    public java.util.List<net.minecraft.world.item.ItemStack> getCurativeItems() {
        var cures = new java.util.ArrayList<net.minecraft.world.item.ItemStack>();
        cures.add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MILK_BUCKET));
        cures.add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.HONEY_BOTTLE));
        return cures;
    }
}

package com.hp.thermalshockreforged.entity.electricsphere;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.MaterialColor;

public final class ElectricSphereConstructorBlock extends Block {
    public ElectricSphereConstructorBlock() { super(BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.METAL).sound(SoundType.BAMBOO).strength(1, 99)); }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.BlockGetter context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("block.thermal_shock_reforged.electric_sphere_constructor.description_0"));
        lines.add(Component.translatable("block.thermal_shock_reforged.electric_sphere_constructor.description_1"));
    }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!(level instanceof ServerLevel server) || oldState.is(this) || !level.getBlockState(pos).is(this)) return;
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        var sphere = ElectricSphereContent.ELECTRIC_SPHERE.get().spawn(server, null, null, null, pos, MobSpawnType.MOB_SUMMONED, false, false);
        if (sphere != null && server.getEntity(sphere.getUUID()) == sphere) sphere.setYRot(server.random.nextFloat() * 360);
        else { if (sphere != null) sphere.discard(); Block.dropResources(state, server, pos); }
    }
}

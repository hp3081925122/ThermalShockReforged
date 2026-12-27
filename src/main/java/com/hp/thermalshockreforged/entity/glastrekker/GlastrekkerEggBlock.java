package com.hp.thermalshockreforged.entity.glastrekker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.phys.BlockHitResult;

public final class GlastrekkerEggBlock extends Block {
    public GlastrekkerEggBlock() { super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.QUARTZ).sound(SoundType.CALCITE).strength(.8F, .2F).friction(.7F)); }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 10; }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.BlockGetter context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("block.thermal_shock_reforged.glastrekker_egg.description_0"));
    }
    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.FLINT_AND_STEEL)) {
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                BlockPos target = pos.offset(x, 0, z);
                if ((!target.equals(pos) && !level.isEmptyBlock(target)) || !level.mayInteract(player, target)
                        || !player.mayUseItemAt(target, hit.getDirection(), stack)) return InteractionResult.FAIL;
            }
            if (!level.isClientSide) {
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                    var block = x == 0 && z == 0 ? com.hp.thermalshockreforged.content.winter.WinterContent.YOLK
                            : com.hp.thermalshockreforged.content.winter.WinterContent.ALBUMEN;
                    level.setBlock(pos.offset(x, 0, z), block.get().defaultBlockState(), 3);
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (!stack.is(Items.BONE_MEAL)) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 12, .9, .9, .9, .05);
            server.playSound(null, pos, com.hp.thermalshockreforged.backport.BackportSounds.get("sniffer_egg.crack"), SoundSource.BLOCKS, 1, 2);
            if (server.random.nextDouble() < .1) {
                var newborn = GlastrekkerContent.GLASTREKKER.get().spawn(server, null, null, null, pos, MobSpawnType.MOB_SUMMONED, false, false);
                if (newborn != null && !newborn.isRemoved() && newborn.isAddedToWorld()) {
                    newborn.setYRot(server.random.nextFloat() * 360);
                    server.destroyBlock(pos, false);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        return result;
    }
}

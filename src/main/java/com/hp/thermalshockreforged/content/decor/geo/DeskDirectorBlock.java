package com.hp.thermalshockreforged.content.decor.geo;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

import com.hp.thermalshockreforged.content.npc.sopel.*;
import com.hp.thermalshockreforged.entity.sopel.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;

public final class DeskDirectorBlock extends GeoDecorBlock.Directional {
    private static final String PHASE = "SopelIntroPhase";
    private static final String PLAYER = "SopelIntroPlayer";
    DeskDirectorBlock() { super(GeoDecorKind.DESK_DIRECTOR); }
    private void open(Player player, BlockPos pos) {
        if (player instanceof ServerPlayer server) SopelContent.open(server, pos, SopelPage.INTRO_1);
    }
    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) { open(player, pos); return InteractionResult.SUCCESS; }
    private InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) { open(player, pos); return InteractionResult.SUCCESS; }
    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        level.addParticle(SopelEntityContent.FLAME.get(), pos.getX() + .5, pos.getY() + 2, pos.getZ() + .5, 0, 0, 0);
    }
    public static void begin(ServerPlayer player, BlockPos pos) {
        var level = player.getLevel();
        var state = level.getBlockState(pos);
        var desk = level.getBlockEntity(pos);
        if (!(state.getBlock() instanceof DeskDirectorBlock block) || desk == null || desk.getPersistentData().contains(PHASE)) return;
        desk.getPersistentData().putUUID(PLAYER, player.getUUID());
        desk.getPersistentData().putInt(PHASE, 1);
        desk.setChanged();
        level.setBlock(pos, state.setValue(ANIMATION, 1), 3);
        beep(level, pos);
        level.scheduleTick(pos, block, 5);
    }

    private static void beep(ServerLevel level, BlockPos pos) {
        var bit = Registry.SOUND_EVENT.get(new ResourceLocation("block.note_block.bit"));
        level.playSound(null, pos, bit, SoundSource.HOSTILE, 1, 4);
        level.playSound(null, pos, bit, SoundSource.HOSTILE, 1, -2);
    }

    @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        var desk = level.getBlockEntity(pos);
        if (desk == null) return;
        var data = desk.getPersistentData();
        int phase = data.getInt(PHASE);
        if (phase == 0) return;
        data.putInt(PHASE, phase + 1);
        desk.setChanged();
        if (phase <= 3) {
            beep(level, pos);
            level.scheduleTick(pos, this, phase == 3 ? 10 : 5);
        } else if (phase == 4) {
            level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1, 1);
            level.playSound(null, pos, Registry.SOUND_EVENT.get(new ResourceLocation("entity.firework_rocket.shoot")), SoundSource.HOSTILE, 1, 1);
            var damage = "errant_damage";
            var source = com.hp.thermalshockreforged.content.ModDamageTypes.source(damage);
            var origin = Vec3.atLowerCornerOf(pos);
            for (var player : level.getEntitiesOfClass(Player.class, new AABB(origin, origin).inflate(2.5))) player.hurt(source, 10);
            if (data.hasUUID(PLAYER) && level.getEntity(data.getUUID(PLAYER)) instanceof ServerPlayer player) {
                var stone = Registry.ITEM.get(SopelEntityContent.id("virustone"));
                player.getInventory().clearOrCountMatchingItems(stack -> stack.is(stone), 1, player.inventoryMenu.getCraftSlots());
            }
            level.scheduleTick(pos, this, 15);
        } else {
            BlockPos spawn = pos.relative(state.getValue(FACING), 9).below();
            if (!level.hasChunkAt(spawn) || SopelEntityContent.SOPEL.get().spawn(level, null, null, null, spawn, MobSpawnType.MOB_SUMMONED, false, false) == null) {
                level.scheduleTick(pos, this, 20);
                return;
            }
            level.removeBlock(pos, false);
        }
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result != InteractionResult.PASS) return result;
        return hand == InteractionHand.MAIN_HAND ? useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
    }
}

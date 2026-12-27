package com.hp.thermalshockreforged.content.farming;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import java.util.List;
import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.gardenling.GardenlingEntity;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;

public final class FarmSeedBlock extends Block implements EntityBlock {
    public final CropKind kind;
    public FarmSeedBlock(CropKind kind) {
        super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, true, false, false)).color(MaterialColor.PLANT).sound(SoundType.GRASS).strength(.5f, 0).noCollission().noOcclusion().isRedstoneConductor((s, l, p) -> false));
        this.kind = kind;
    }
    @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.BlockGetter context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("block.thermal_shock_reforged." + kind.id + "_seed.description_0"));
    }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 0; }
    @Override public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) { return true; }
    @Override public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return Shapes.empty(); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new SeedBlockEntity(kind, pos, state); }
    private boolean checkSoil(Level level, BlockPos pos) {
        if (level.getBlockState(pos.below()).is(FarmingContent.PLANTER_POT.get()) || level.getBlockState(pos.below()).is(FarmingContent.PLANTER_BOX.get())) return true;
        if (!level.isClientSide) {
            var current = level.getBlockState(pos);
            if (current.is(this) && level.destroyBlock(pos, false) && !level.getBlockState(pos).is(this)) Block.dropResources(current, level, pos, null);
        }
        return false;
    }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving) {
        super.onPlace(state, level, pos, previous, moving);
        level.scheduleTick(pos, this, 30);
        if (!checkSoil(level, pos) || level.isClientSide) return;
        if (level.getBlockEntity(pos) instanceof SeedBlockEntity seed) {
            seed.getPersistentData().putBoolean("thirsty", false);
            seed.getPersistentData().putDouble("waterings", 0);
            changed(level, pos, seed);
        }
    }
    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        super.neighborChanged(state, level, pos, block, from, moving);
        checkSoil(level, pos);
    }
    private static void changed(Level level, BlockPos pos, SeedBlockEntity seed) {
        seed.setChanged();
        var state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, 3);
    }
    @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        if (level.getBlockEntity(pos) instanceof SeedBlockEntity seed) {
            var data = seed.getPersistentData();
            if (!data.getBoolean("thirsty") && (!kind.gardenling || !level.getEntitiesOfClass(GardenlingEntity.class,
                    AABB.ofSize(Vec3.atLowerCornerOf(pos), 16, 16, 16), entity -> true).isEmpty())
                    && random.nextDouble() < (kind.gardenling ? .00275 : .0026)) {
                data.putBoolean("thirsty", true);
                changed(level, pos, seed);
            }
            if (data.getBoolean("thirsty")) level.sendParticles(ParticleTypes.FALLING_WATER, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 5, .3, .3, .3, 0);
        }
        level.scheduleTick(pos, this, 30);
    }
    private void water(Level level, BlockPos pos, Player player) {
        if (!(level instanceof ServerLevel server) || !(level.getBlockEntity(pos) instanceof SeedBlockEntity seed)) return;
        var data = seed.getPersistentData();
        boolean watering = Registry.ITEM.getKey(player.getMainHandItem().getItem()).equals(new ResourceLocation("thermal_shock_reforged", "watering_can")) && data.getBoolean("thirsty");
        double waterings = data.getDouble("waterings");
        if (kind == CropKind.BARBUBBLE && (watering && waterings == 2 || waterings == 3)
                && (pos.getY() + 1 >= server.getMaxBuildHeight() || !level.getBlockState(pos.above()).getMaterial().isReplaceable())) {
            ThermalShockReforged.LOGGER.debug("Barbubble maturation blocked: position={}, upper={}, waterings={}", pos, level.getBlockState(pos.above()), waterings);
            return;
        }
        if (watering) {
            data.putBoolean("thirsty", false);
            data.putDouble("waterings", data.getDouble("waterings") + 1);
            changed(level, pos, seed);
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.NEUTRAL, .8f, 1);
        }
        if (data.getDouble("waterings") == 3) {
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.NEUTRAL, .8f, 1);
            level.playSound(null, pos, SoundEvents.FLOWERING_AZALEA_PLACE, SoundSource.NEUTRAL, 1, 1);
            if (kind == CropKind.BARBUBBLE) {
                server.getStructureManager().getOrCreate(new ResourceLocation("thermal_shock_reforged", "planted_barbubble"))
                        .placeInWorld(server, pos, pos, new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setIgnoreEntities(false), server.random, 3);
            } else level.setBlock(pos, FarmingContent.crop(kind).defaultBlockState(), 3);
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + .5, pos.getY(), pos.getZ() + .5, 15, .5, 1, .5, .1);
            if (player instanceof ServerPlayer sp) {
                var advancement = server.getServer().getAdvancements().getAdvancement(new ResourceLocation("thermal_shock_reforged", "garden_plant_get"));
                if (advancement != null) {
                    var progress = sp.getAdvancements().getOrStartProgress(advancement);
                    if (!progress.isDone()) for (String criterion : progress.getRemainingCriteria()) sp.getAdvancements().award(advancement, criterion);
                }
            }
        }
    }
    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        water(level, pos, player);
        return InteractionResult.SUCCESS;
    }
    private InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        water(level, pos, player);
        return InteractionResult.SUCCESS;
    }
    @Override public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) { return level.getBlockEntity(pos) instanceof SeedBlockEntity seed ? seed : null; }
    @Override public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        super.triggerEvent(state, level, pos, id, param);
        return level.getBlockEntity(pos) instanceof SeedBlockEntity seed && seed.triggerEvent(id, param);
    }
    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock())) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof SeedBlockEntity seed) {
                Containers.dropContents(level, pos, seed);
                level.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, level, pos, replacement, moving);
        }
    }
    @Override public boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SeedBlockEntity seed ? AbstractContainerMenu.getRedstoneSignalFromContainer(seed) : 0;
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result != InteractionResult.PASS) return result;
        return hand == InteractionHand.MAIN_HAND ? useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
    }
}

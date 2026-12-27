package com.hp.thermalshockreforged.content.machines;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.decor.geo.GeoDecorBlock;
import com.hp.thermalshockreforged.content.decor.geo.GeoDecorKind;
import com.hp.thermalshockreforged.content.recipe.ExtractionRecipe;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class ExtractorBlock extends GeoDecorBlock.Waterlogged {
    public static final IntegerProperty PROCESS_ANIMATION = IntegerProperty.create("animation", 0, 2);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public ExtractorBlock() { super(GeoDecorKind.EXTRACTOR); registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH)); }
    @Override protected IntegerProperty animationProperty() { return PROCESS_ANIMATION; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { super.createBlockStateDefinition(builder); builder.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return super.getStateForPlacement(context).setValue(FACING, context.getHorizontalDirection().getOpposite()); }
    @Override public BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
    @Override public BlockState mirror(BlockState state, Mirror mirror) { return state.rotate(mirror.getRotation(state.getValue(FACING))); }

    private boolean process(ItemStack input, Level level, BlockPos pos, Player player) {
        var recipe = ExtractionRecipe.find(level, input);
        if (recipe == null) return false;
        if (!(level instanceof ServerLevel server)) return true;
        Advancement advancement = null;
        if (recipe.advancement().isPresent()) {
            advancement = server.getServer().getAdvancements().getAdvancement(recipe.advancement().get());
            if (advancement == null) {
                ThermalShockReforged.LOGGER.debug("Extractor advancement unavailable; keeping input: player={}, position={}, advancement={}", player.getUUID(), pos, recipe.advancement().get());
                return true;
            }
        }
        var inputId = Registry.ITEM.getKey(input.getItem());
        boolean consumed = !player.getAbilities().instabuild;
        if (consumed) input.shrink(1);
        for (var output : recipe.outputs()) {
            if (!output.guaranteed()) continue;
            int repeat = output.repeat().sample(server.random);
            for (int count = 0; count < repeat; count++) {
                if (!MachineContent.drop(server, pos.getX(), pos.getY(), pos.getZ(), output.item().copy())) {
                    if (consumed) input.grow(1);
                    ThermalShockReforged.LOGGER.debug("Extractor output rejected; input restored: player={}, position={}, input={}", player.getUUID(), pos, inputId);
                    return true;
                }
            }
        }
        if (recipe.experience().isPresent()) {
            var experience = recipe.experience().get();
            int orbs = experience.orbs().sample(server.random);
            for (int count = 0; count < orbs; count++) server.addFreshEntity(new ExperienceOrb(server, pos.getX(), pos.getY(), pos.getZ(), experience.value()));
        }
        if (recipe.levels() > 0) player.giveExperienceLevels(recipe.levels());
        for (var output : recipe.outputs()) {
            if (output.guaranteed() || server.random.nextFloat() >= output.chance()) continue;
            int repeat = output.repeat().sample(server.random);
            for (int count = 0; count < repeat; count++) MachineContent.drop(server, pos.getX(), pos.getY(), pos.getZ(), output.item().copy());
        }
        for (var sound : recipe.sounds()) sound.play(server, pos, SoundSource.NEUTRAL);
        if (recipe.particleBlock().isPresent()) server.levelEvent(2001, pos, Block.getId(recipe.particleBlock().get().value().defaultBlockState()));
        if (advancement != null && player instanceof ServerPlayer owner) {
            var progress = owner.getAdvancements().getOrStartProgress(advancement);
            if (!progress.isDone()) for (String criterion : progress.getRemainingCriteria()) owner.getAdvancements().award(advancement, criterion);
        }
        ThermalShockReforged.LOGGER.debug("Extraction completed: player={}, position={}, input={}", player.getUUID(), pos, inputId);
        return true;
    }
    private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (process(stack, level, pos, player)) return InteractionResult.SUCCESS;
        if (hand == InteractionHand.MAIN_HAND && ExtractionRecipe.find(level, player.getOffhandItem()) != null) return InteractionResult.CONSUME_PARTIAL;
        return InteractionResult.SUCCESS;
    }
    private InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) { return InteractionResult.SUCCESS; }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result == InteractionResult.CONSUME_PARTIAL) return InteractionResult.PASS;
        if (result != InteractionResult.PASS) return result;
        return hand == InteractionHand.MAIN_HAND ? useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
    }
}

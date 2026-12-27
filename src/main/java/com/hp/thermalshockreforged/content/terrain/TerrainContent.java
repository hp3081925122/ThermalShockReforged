package com.hp.thermalshockreforged.content.terrain;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class TerrainContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    public static final RegistryObject<Block> GRASSY_SHALE = BLOCKS.register("grassy_shale", () -> new GrassyShaleBlock(false));
    public static final RegistryObject<Block> TWILIT_GRASSY_SHALE = BLOCKS.register("twilit_grassy_shale", () -> new GrassyShaleBlock(false,
            BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.BASEDRUM, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.COLOR_PURPLE)
                    .sound(SoundType.NETHERRACK).strength(1, 5).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> SLUSH = BLOCKS.register("slush", () -> new GrassyShaleBlock(true, BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.CLAY).sound(SoundType.GRAVEL).strength(0.8F, 4).friction(0.7F)));
    public static final RegistryObject<Block> SNOWY_SHALE = BLOCKS.register("snowy_shale", () -> new GrassyShaleBlock(true));
    public static final RegistryObject<Block> SNOWY_COBALT = BLOCKS.register("snowy_cobalt", () -> new PlantSoilBlock(cobaltProperties(MaterialColor.SNOW)));
    public static final RegistryObject<Block> COBALT = BLOCKS.register("cobalt", CobaltBlock::new);
    public static final RegistryObject<Block> VEINROOT = BLOCKS.register("veinroot", VeinrootBlock::new);
    public static final RegistryObject<Block> VEINROOT_ENDS = BLOCKS.register("veinroot_ends", VeinrootBlock::new);
    public static final RegistryObject<Block> INFESTED_LOG = BLOCKS.register("infested_log", InfestedLogBlock::new);
    public static final RegistryObject<Block> LOQUE_GRASS = BLOCKS.register("loque_grass", TerrainFlowerBlock::new);
    public static final RegistryObject<Block> TALL_FROSTED_GRASS = BLOCKS.register("tall_frosted_grass", TerrainFlowerBlock::new);
    public static final RegistryObject<Block> SHORT_LOQUE_GRASS = BLOCKS.register("short_loque_grass", TerrainFlowerBlock::new);
    public static final RegistryObject<Block> VERMILLION_MOSS = BLOCKS.register("vermillion_moss", () -> new PlantSoilBlock(
            BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.BASEDRUM, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.COLOR_RED)
                    .sound(SoundType.NYLIUM).strength(1.6F, 10.0F).requiresCorrectToolForDrops().speedFactor(0.9F).jumpFactor(0.9F)));
    public static final RegistryObject<Block> ADAMANTINE_SPICE_BLOCK = BLOCKS.register("adamantine_spice_block", () -> new SpiceFallingBlock(
            BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.SNARE, PushReaction.NORMAL, false, false, false, false, false)).color(MaterialColor.COLOR_LIGHT_GRAY).sound(SoundType.GRAVEL).strength(0.7F, 12.0F)));

    public static final RegistryObject<Block> LOQUE_LEAVES = BLOCKS.register("loque_leaves", () -> new UnderbrushLeaves(MaterialColor.COLOR_LIGHT_BLUE, 8, false));
    public static final RegistryObject<Block> DARK_LOQUE_LEAVES = BLOCKS.register("dark_loque_leaves", () -> new UnderbrushLeaves(MaterialColor.COLOR_BLUE, 12, false));
    public static final RegistryObject<Block> PURIFIED_LOQUE_LEAVES = BLOCKS.register("purified_loque_leaves", () -> new UnderbrushLeaves(MaterialColor.COLOR_LIGHT_BLUE, 8, false));
    public static final RegistryObject<Block> DULL_LEAVES = BLOCKS.register("dull_leaves", UnderbrushLeaves.Dull::new);

    public static final RegistryObject<Block> OCHRE_LEAVES = BLOCKS.register("ochre_leaves", () -> new SnowCoveredLeaves(false));
    public static final RegistryObject<Block> BRIGHT_OCHRE_LEAVES = BLOCKS.register("bright_ochre_leaves", () -> new SnowCoveredLeaves(true));
    public static final RegistryObject<Block> OCHRE_SAPLING = BLOCKS.register("ochre_sapling", () -> new ThermalSaplingBlock("ochre", "loque_birch_tree"));
    public static final RegistryObject<Block> BREATHER_SPONGE = BLOCKS.register("breather_sponge", BreatherSpongeBlock::new);

    public static final RegistryObject<Block> SHIVER_LEAVES = BLOCKS.register("shiver_leaves", () -> new SnowCoveredLeaves(MaterialColor.COLOR_PURPLE, 12, false));
    public static final RegistryObject<Block> DARK_SHIVER_LEAVES = BLOCKS.register("dark_shiver_leaves", () -> new SnowCoveredLeaves(MaterialColor.COLOR_PURPLE, 12, false));
    public static final RegistryObject<Block> SHIVERGLITTER_SAPLING = BLOCKS.register("shiverglitter_sapling", () -> new ThermalSaplingBlock("shiverglitter", "shiverglitter_tree"));

    static {
        ITEMS.register(GRASSY_SHALE.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(GRASSY_SHALE.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(TWILIT_GRASSY_SHALE.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(TWILIT_GRASSY_SHALE.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(SNOWY_SHALE.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(SNOWY_SHALE.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(SNOWY_COBALT.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(SNOWY_COBALT.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(COBALT.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(COBALT.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(SLUSH.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(SLUSH.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(SHIVER_LEAVES.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(SHIVER_LEAVES.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(DARK_SHIVER_LEAVES.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(DARK_SHIVER_LEAVES.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(SHIVERGLITTER_SAPLING.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(SHIVERGLITTER_SAPLING.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(OCHRE_LEAVES.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(OCHRE_LEAVES.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(BRIGHT_OCHRE_LEAVES.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(BRIGHT_OCHRE_LEAVES.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(OCHRE_SAPLING.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(OCHRE_SAPLING.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(BREATHER_SPONGE.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(BREATHER_SPONGE.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(LOQUE_LEAVES.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(LOQUE_LEAVES.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(DARK_LOQUE_LEAVES.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(DARK_LOQUE_LEAVES.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(PURIFIED_LOQUE_LEAVES.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(PURIFIED_LOQUE_LEAVES.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(DULL_LEAVES.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(DULL_LEAVES.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(VEINROOT.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(VEINROOT.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(VEINROOT_ENDS.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(VEINROOT_ENDS.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(INFESTED_LOG.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(INFESTED_LOG.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(LOQUE_GRASS.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(LOQUE_GRASS.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(TALL_FROSTED_GRASS.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(TALL_FROSTED_GRASS.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(SHORT_LOQUE_GRASS.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(SHORT_LOQUE_GRASS.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(VERMILLION_MOSS.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(VERMILLION_MOSS.get(), new net.minecraft.world.item.Item.Properties()));
        ITEMS.register(ADAMANTINE_SPICE_BLOCK.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(ADAMANTINE_SPICE_BLOCK.get(), new net.minecraft.world.item.Item.Properties()));
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    private static BlockBehaviour.Properties cobaltProperties(MaterialColor color) {
        return BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.BASEDRUM, PushReaction.NORMAL, false, false, false, false, false)).color(color)
                .sound(SoundType.ANCIENT_DEBRIS).strength(1.0F, 8.001806F).requiresCorrectToolForDrops();
    }

    private static class PlantSoilBlock extends Block {
        private PlantSoilBlock(Properties properties) {
            super(properties);
        }

        @Override
        public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction facing, net.minecraftforge.common.IPlantable plant) {
            return true;
        }
    }

    private static final class GrassyShaleBlock extends PlantSoilBlock {
        private final boolean snowy;

        private GrassyShaleBlock(boolean snowy) {
            this(snowy, Properties.of(LegacyMaterial.of(NoteBlockInstrument.BASEDRUM, PushReaction.NORMAL, false, false, false, false, false)).color(snowy ? MaterialColor.SNOW : MaterialColor.GRASS)
                    .sound(SoundType.NETHERRACK).strength(1.0F, 5.0F).requiresCorrectToolForDrops());
        }
        private GrassyShaleBlock(boolean snowy, Properties properties) { super(properties); this.snowy = snowy; }

        @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
            return result;
        }

        private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                Player player, InteractionHand hand, BlockHitResult hit) {
            if (player.isShiftKeyDown() || !player.getMainHandItem().is(Items.BONE_MEAL) || hit.getDirection() != Direction.UP
                    || !level.getBlockState(pos.above()).getMaterial().isReplaceable()) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide) {
                Block plant = state.is(TWILIT_GRASSY_SHALE.get()) ? com.hp.thermalshockreforged.content.plants.PlantContent.TWILIT_SHRUB.get()
                        : snowy ? (level.random.nextBoolean() ? TALL_FROSTED_GRASS.get() : SHORT_LOQUE_GRASS.get()) : LOQUE_GRASS.get();
                if (level.setBlock(pos.above(), plant.defaultBlockState(), 3) && !player.getAbilities().instabuild) {
                    player.getMainHandItem().shrink(1);
                }
            }
            return InteractionResult.SUCCESS;
        }
    }

    private static final class CobaltBlock extends Block {
        public static final IntegerProperty BLOCKSTATE = IntegerProperty.create("blockstate", 0, 2);

        private CobaltBlock() {
            super(cobaltProperties(MaterialColor.COLOR_BLUE).lightLevel(state -> switch (state.getValue(BLOCKSTATE)) {
                case 1 -> 5;
                case 2 -> 15;
                default -> 0;
            }));
            registerDefaultState(stateDefinition.any().setValue(BLOCKSTATE, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(BLOCKSTATE);
        }

        @Override
        public void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving) {
            super.onPlace(state, level, pos, previous, moving);
            int lightState = pos.getY() <= -32 ? 2 : pos.getY() <= 16 ? 1 : 0;
            if (state.getValue(BLOCKSTATE) != lightState) {
                level.setBlock(pos, state.setValue(BLOCKSTATE, lightState), 3);
            }
        }
    }

    private static final class TerrainFlowerBlock extends FlowerBlock {
        private TerrainFlowerBlock() {
            super(MobEffects.FIRE_RESISTANCE, 5,
                    Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.DESTROY, false, true, true, false, false)).color(MaterialColor.PLANT).sound(SoundType.GRASS).instabreak().noCollission()
                            .offsetType(BlockBehaviour.OffsetType.XZ));
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
            return 100;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
            return 60;
        }
    }

    private static final class SpiceFallingBlock extends FallingBlock {

        private SpiceFallingBlock(Properties properties) {
            super(properties);
        }



        @Override
        public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
            return 15;
        }
    }
}

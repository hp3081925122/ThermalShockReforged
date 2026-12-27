package com.hp.thermalshockreforged.content.winter;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialStairBlock;
import com.hp.thermalshockreforged.content.atlas.*;
import com.hp.thermalshockreforged.content.utility.UtilityContent;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

public final class WinterContent {
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.BLOCKS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ITEMS, ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, ThermalShockReforged.MOD_ID);
    public static final List<String> EFFECTS = List.of("cryo_flame", "pyro_flame", "cloro_flame", "ferro_flame", "goo_fart", "poison_burst");
    public static final RegistryObject<Block> YOLK = block("really_big_yolk", Yolk::new);
    public static final RegistryObject<Block> ALBUMEN = block("really_big_albumen", Albumen::new);

    private static RegistryObject<Block> block(String id, Supplier<Block> factory) {
        RegistryObject<Block> block = BLOCKS.register(id, factory);
        ITEMS.register(block.getId().getPath(), () -> new net.minecraft.world.item.BlockItem(block.get(), new net.minecraft.world.item.Item.Properties()));
        return block;
    }

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.BASEDRUM, PushReaction.NORMAL, false, false, false, false, false)).sound(SoundType.NETHERITE_BLOCK)
                .strength(2, 30).requiresCorrectToolForDrops();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(ThermalShockReforged.MOD_ID, path);
    }

    public static void award(ServerPlayer player, String path) {
        var advancement = player.server.getAdvancements().getAdvancement(id(path));
        if (advancement == null) return;
        var progress = player.getAdvancements().getOrStartProgress(advancement);
        if (!progress.isDone()) for (String key : progress.getRemainingCriteria()) player.getAdvancements().award(advancement, key);
    }

    public static void register(IEventBus bus) {
        for (String effect : EFFECTS) PARTICLES.register(effect, () -> new SimpleParticleType(true));
        for (String prefix : List.of("combinite", "combinite_panel")) {
            block(prefix.equals("combinite") ? prefix + "_block" : prefix, () -> new Block(metal()));
            block(prefix + "_slab", () -> new SlabBlock(metal().dynamicShape()));
            block(prefix + "_stairs", () -> new MaterialStairBlock(metal().dynamicShape(), 30, false, -1, -1, -1));
            block(prefix + "_wall", () -> new WallBlock(metal().dynamicShape()));
        }
        block("combinite_glass", Glass::new);
        block("combinite_glass_pane", () -> new IronBarsBlock(metal().sound(SoundType.GLASS).noOcclusion().isRedstoneConductor((s,l,p) -> false)) {});
        block("combinite_door", Door::new);
        block("ooey_gooey_block", () -> new Block(BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).sound(SoundType.GLASS).strength(.4F, 1).requiresCorrectToolForDrops()));
        block("flowering_loque_leaves", () -> new Block(BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, true, false, false, false, false)).sound(SoundType.GRASS).strength(.1F, 0).noOcclusion()) {
            @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 8; }
        });
        block("slaughter_stripes", Stripes::new);
        for (String element : List.of("cryonic", "pyrogenic", "resplendent", "inexorable")) {
            String flame = switch (element) {
                case "cryonic" -> "cryo_flame";
                case "pyrogenic" -> "pyro_flame";
                case "resplendent" -> "cloro_flame";
                default -> "ferro_flame";
            };
            block(element + "_candleflower", () -> new Candleflower(flame));
        }
        ITEMS.register("loose_button", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
        ITEMS.register("ooey_gooey", () -> new Item(new Item.Properties()));
        ITEMS.register("special_ruby", () -> new Item(new Item.Properties().stacksTo(3).rarity(Rarity.EPIC)) {
            @Override public boolean isFoil(ItemStack stack) { return true; }
        });
        for (String energy : List.of("resplendent_energy", "inexorable_energy"))
            ITEMS.register(energy, () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        ITEMS.register("crystal_lemon", () -> new Item(new Item.Properties().rarity(Rarity.RARE).food(
                new FoodProperties.Builder().nutrition(6).saturationMod(.4F).build())) {
            @Override public int getUseDuration(ItemStack stack) { return 16; }
            @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
                ItemStack result = super.finishUsingItem(stack, level, entity);
                if (!level.isClientSide) {
                    level.playSound(null, entity.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 1, 1);
                    entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100));
                    entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1));
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 2));
                    entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40));
                }
                return result;
            }
        });
        BLOCKS.register(bus);
        ITEMS.register(bus);
        PARTICLES.register(bus);
    }

    private static final class Candleflower extends Block {
        private final ResourceLocation flame;
        Candleflower(String flame) {
            super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).sound(SoundType.BAMBOO_SAPLING).strength(.35F, 0).lightLevel(s -> 10)
                    .noOcclusion().randomTicks().isRedstoneConductor((s,l,p) -> false));
            this.flame = id(flame);
        }
        @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return box(6.5, 0, 6.5, 9.5, 7, 9.5);
        }
        @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (Registry.PARTICLE_TYPE.get(flame) instanceof SimpleParticleType type)
                level.addParticle(type, pos.getX() + .5, pos.getY() + .8, pos.getZ() + .5, 0, 0, 0);
        }
    }

    private static final class Stripes extends Block {
        Stripes() { super(Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.BLOCK, false, false, false, false, false)).sound(SoundType.STONE).strength(-1, 3600000).noOcclusion()
                .isRedstoneConductor((s,l,p) -> false)); }
        @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 15; }
        @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return box(1, 1, 1, 15, 15, 15);
        }
        @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
            if (level.isClientSide) return;
            boolean palace = level.dimension().equals(AtlasContent.PALACE);
            entity.hurt(net.minecraft.world.damagesource.DamageSource.GENERIC, palace ? 2 : 20);
            entity.makeStuckInBlock(Blocks.AIR.defaultBlockState(), new Vec3(.25, .05, .25));
            if (palace) {
                Vec3 target = entity instanceof Player player ? AtlasCoordinates.get(player, AtlasContent.PALACE) : Vec3.ZERO;
                entity.teleportTo(target.x, target.y, target.z);
            }
        }
    }

    private static final IntegerProperty VARIANT = IntegerProperty.create("blockstate", 0, 1);

    private static final class Door extends Block {
        private static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
        Door() {
            super(metal().noOcclusion().isRedstoneConductor((s,l,p) -> false));
            registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(VARIANT, 0));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(VARIANT, FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()); }
        @Override public BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
        @Override public BlockState mirror(BlockState state, Mirror mirror) { return state.rotate(mirror.getRotation(state.getValue(FACING))); }
        @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            double top = state.getValue(VARIANT) == 1 ? .1 : 32;
            return state.getValue(FACING).getAxis() == Direction.Axis.X ? box(6.5, 0, -16, 9.5, top, 32) : box(-16, 0, 6.5, 32, top, 9.5);
        }
        @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            return hand == InteractionHand.MAIN_HAND ? useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
        }

        private InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.cycle(VARIANT), 3);
                var sound = Registry.SOUND_EVENT.get(id(state.getValue(VARIANT) == 0 ? "big_door_open" : "big_door_close"));
                if (sound != null) level.playSound(null, pos, sound, SoundSource.NEUTRAL, 1, 1);
            }
            return InteractionResult.SUCCESS;
        }
    }

    private static final class Glass extends Block {
        Glass() { super(metal().sound(SoundType.GLASS).noOcclusion().isRedstoneConductor((s,l,p) -> false)); }
        @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 5; }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(VARIANT); }
        @Override public boolean skipRendering(BlockState state, BlockState other, Direction side) { return other.is(this) || super.skipRendering(state, other, side); }
        @Override public void appendHoverText(ItemStack stack, net.minecraft.world.level.BlockGetter context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("block.thermal_shock_reforged.combinite_glass.description_0"));
        }
        @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            InteractionResult result = useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
            return result;
        }

        private InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!stack.is(UtilityContent.CHISEL.get()) || player.isShiftKeyDown()) return InteractionResult.PASS;
            if (!level.isClientSide) {
                level.setBlock(pos, state.cycle(VARIANT), 3);
                level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.NEUTRAL, 1, 1);
            }
            return InteractionResult.SUCCESS;
        }
    }

    private static InteractionResult eat(Level level, BlockPos pos, Player player) {
        if (player instanceof ServerPlayer server && level.mayInteract(player, pos) && level.destroyBlock(pos, false)) {
            var food = player.getFoodData();
            food.setFoodLevel(Math.min(20, food.getFoodLevel() + 4));
            award(server, "egg_get");
        }
        return InteractionResult.SUCCESS;
    }

    private static BlockBehaviour.Properties egg() { return BlockBehaviour.Properties.of(LegacyMaterial.of(NoteBlockInstrument.HARP, PushReaction.NORMAL, false, false, false, false, false)).sound(SoundType.WOOL).strength(.1F).noOcclusion().isRedstoneConductor((s,l,p) -> false);
    }

    private static final class Yolk extends Block {
        Yolk() { super(egg()); }
        @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            return hand == InteractionHand.MAIN_HAND ? useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
        }

        private InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) { return eat(level, pos, player); }
    }

    private static final class Albumen extends SlabBlock {
        Albumen() { super(egg().dynamicShape()); }
        @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            return hand == InteractionHand.MAIN_HAND ? useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
        }

        private InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) { return eat(level, pos, player); }
    }
    }

package com.hp.thermalshockreforged.content.winter;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.MaterialStairBlock;
import com.hp.thermalshockreforged.content.atlas.*;
import com.hp.thermalshockreforged.content.utility.UtilityContent;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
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
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

public final class WinterContent {
    private static final DeferredRegister.Blocks BLOCKS = com.hp.thermalshockreforged.ModRegistration.blocks(ThermalShockReforged.MOD_ID);
    private static final DeferredRegister.Items ITEMS = com.hp.thermalshockreforged.ModRegistration.items(ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, ThermalShockReforged.MOD_ID);
    public static final List<String> EFFECTS = List.of("cryo_flame", "pyro_flame", "cloro_flame", "ferro_flame", "goo_fart", "poison_burst");
    public static final DeferredBlock<Block> YOLK = block("really_big_yolk", Yolk::new);
    public static final DeferredBlock<Block> ALBUMEN = block("really_big_albumen", Albumen::new);

    private static DeferredBlock<Block> block(String id, Supplier<Block> factory) {
        DeferredBlock<Block> block = BLOCKS.register(id, factory);
        if ("combinite_glass".equals(id)) {
            ITEMS.register(id, () -> new BlockItem(block.get(), com.hp.thermalshockreforged.ModRegistration.blockItem(block.get())) {
                @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
                    super.appendHoverText(stack, context, display, tooltip, flag);
                    tooltip.accept(Component.translatable("block.thermal_shock_reforged.combinite_glass.description_0"));
                }
            });
        } else ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    private static BlockBehaviour.Properties metal() {
        return com.hp.thermalshockreforged.ModRegistration.block().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.NETHERITE_BLOCK)
                .strength(2, 30).requiresCorrectToolForDrops();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, path);
    }

    public static void award(ServerPlayer player, String path) {
        var advancement = player.level().getServer().getAdvancements().get(id(path));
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
            block(prefix + "_wall", () -> new WallBlock(metal().dynamicShape().forceSolidOn()));
        }
        block("combinite_glass", Glass::new);
        block("combinite_glass_pane", () -> new IronBarsBlock(metal().sound(SoundType.GLASS).noOcclusion().isRedstoneConductor((s,l,p) -> false)) {});
        block("combinite_door", Door::new);
        block("ooey_gooey_block", () -> new Block(com.hp.thermalshockreforged.ModRegistration.block().sound(SoundType.GLASS).strength(.4F, 1).requiresCorrectToolForDrops()));
        block("flowering_loque_leaves", () -> new Block(com.hp.thermalshockreforged.ModRegistration.block().ignitedByLava().sound(SoundType.GRASS).strength(.1F, 0).noOcclusion()) {
            @Override public int getLightDampening(BlockState state) { return 8; }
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
        ITEMS.register("loose_button", () -> new Item(com.hp.thermalshockreforged.ModRegistration.item().stacksTo(1).rarity(Rarity.UNCOMMON)));
        ITEMS.register("ooey_gooey", () -> new Item(com.hp.thermalshockreforged.ModRegistration.item()));
        ITEMS.register("special_ruby", () -> new Item(com.hp.thermalshockreforged.ModRegistration.item().stacksTo(3).rarity(Rarity.EPIC)) {
            @Override public boolean isFoil(ItemStack stack) { return true; }
        });
        for (String energy : List.of("resplendent_energy", "inexorable_energy"))
            ITEMS.register(energy, () -> new Item(com.hp.thermalshockreforged.ModRegistration.item().rarity(Rarity.UNCOMMON)));
        ITEMS.register("crystal_lemon", () -> new Item(com.hp.thermalshockreforged.ModRegistration.item().rarity(Rarity.RARE).food(
                new FoodProperties.Builder().nutrition(6).saturationModifier(.4F).build())) {
            @Override public int getUseDuration(ItemStack stack, LivingEntity consumer) { return 16; }
            @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
                ItemStack result = super.finishUsingItem(stack, level, entity);
                if (!level.isClientSide()) {
                    level.playSound(null, entity.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 1, 1);
                    entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 100));
                    entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1));
                    entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 2));
                    entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 40));
                }
                return result;
            }
        });
        BLOCKS.register(bus);
        ITEMS.register(bus);
        PARTICLES.register(bus);
    }

    private static final class Candleflower extends Block {
        private final Identifier flame;
        Candleflower(String flame) {
            super(com.hp.thermalshockreforged.ModRegistration.block().sound(SoundType.BAMBOO_SAPLING).strength(.35F, 0).lightLevel(s -> 10)
                    .noOcclusion().randomTicks().isRedstoneConductor((s,l,p) -> false));
            this.flame = id(flame);
        }
        @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return box(6.5, 0, 6.5, 9.5, 7, 9.5);
        }
        @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (BuiltInRegistries.PARTICLE_TYPE.getValue(flame) instanceof SimpleParticleType type)
                level.addParticle(type, pos.getX() + .5, pos.getY() + .8, pos.getZ() + .5, 0, 0, 0);
        }
    }

    private static final class Stripes extends Block {
        Stripes() { super(com.hp.thermalshockreforged.ModRegistration.block().sound(SoundType.STONE).strength(-1, 3600000).noOcclusion()
                .pushReaction(PushReaction.BLOCK).isRedstoneConductor((s,l,p) -> false)); }
        @Override public int getLightDampening(BlockState state) { return 15; }
        @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return box(1, 1, 1, 15, 15, 15);
        }
        @Override protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier effects, boolean precise) {
            if (level.isClientSide()) return;
            boolean palace = level.dimension().equals(AtlasContent.PALACE);
            entity.hurt(level.damageSources().generic(), palace ? 2 : 20);
            entity.makeStuckInBlock(Blocks.AIR.defaultBlockState(), new Vec3(.25, .05, .25));
            if (palace) {
                Vec3 target = entity instanceof Player player ? AtlasCoordinates.get(player, AtlasContent.PALACE) : Vec3.ZERO;
                entity.teleportTo(target.x, target.y, target.z);
            }
        }
    }

    private static final IntegerProperty VARIANT = IntegerProperty.create("blockstate", 0, 1);

    private static final class Door extends Block {
        private static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
        Door() {
            super(metal().noOcclusion().isRedstoneConductor((s,l,p) -> false));
            registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(VARIANT, 0));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(VARIANT, FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()); }
        @Override protected BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
        @Override protected BlockState mirror(BlockState state, Mirror mirror) { return state.rotate(mirror.getRotation(state.getValue(FACING))); }
        @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            double top = state.getValue(VARIANT) == 1 ? .1 : 32;
            return state.getValue(FACING).getAxis() == Direction.Axis.X ? box(6.5, 0, -16, 9.5, top, 32) : box(-16, 0, 6.5, 32, top, 9.5);
        }
        @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.cycle(VARIANT), 3);
                var sound = BuiltInRegistries.SOUND_EVENT.getValue(id(state.getValue(VARIANT) == 0 ? "big_door_open" : "big_door_close"));
                if (sound != null) level.playSound(null, pos, sound, SoundSource.NEUTRAL, 1, 1);
            }
            return InteractionResult.SUCCESS;
        }
    }

    private static final class Glass extends Block {
        Glass() { super(metal().sound(SoundType.GLASS).noOcclusion().isRedstoneConductor((s,l,p) -> false)); }
        @Override public int getLightDampening(BlockState state) { return 5; }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(VARIANT); }
        @Override protected boolean skipRendering(BlockState state, BlockState other, Direction side) { return other.is(this) || super.skipRendering(state, other, side); }
        @Override protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!stack.is(UtilityContent.CHISEL.get()) || player.isShiftKeyDown()) return InteractionResult.TRY_WITH_EMPTY_HAND;
            if (!level.isClientSide()) {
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

    private static BlockBehaviour.Properties egg() { return com.hp.thermalshockreforged.ModRegistration.block().sound(SoundType.WOOL).strength(.1F).noOcclusion().isRedstoneConductor((s,l,p) -> false); }

    private static final class Yolk extends Block {
        Yolk() { super(egg()); }
        @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) { return eat(level, pos, player); }
    }

    private static final class Albumen extends SlabBlock {
        Albumen() { super(egg().dynamicShape()); }
        @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) { return eat(level, pos, player); }
    }
}

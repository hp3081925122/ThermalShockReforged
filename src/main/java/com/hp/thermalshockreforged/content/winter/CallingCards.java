package com.hp.thermalshockreforged.content.winter;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.decor.nativeblocks.NativeDecorContent;
import com.hp.thermalshockreforged.content.npc.concierge.ConciergeEntity;
import com.hp.thermalshockreforged.content.npc.larvae.LarvaeContent;
import com.hp.thermalshockreforged.content.npc.shutterbug.ShutterbugEntity;
import com.hp.thermalshockreforged.world.*;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.*;
import static com.hp.thermalshockreforged.content.winter.WinterContent.id;

public final class CallingCards {
    private static final DeferredRegister.Items ITEMS = com.hp.thermalshockreforged.ModRegistration.items(ThermalShockReforged.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ThermalShockReforged.MOD_ID);
    private static final DeferredItem<Card> SIGNED = ITEMS.register("calling_card_concierge", Card::new);
    private static final DeferredItem<Card> BLANK = ITEMS.register("calling_card_blank", Card::new);
    public static final DeferredHolder<MenuType<?>, MenuType<MoveMenu>> WARN = menu("calling_card_warn", false);
    public static final DeferredHolder<MenuType<?>, MenuType<MoveMenu>> MOVED = menu("concierge_card_move", true);
    private static final BlockPos TREE = new BlockPos(365, 80, 340);
    private static final BlockPos LARVAE = new BlockPos(346, 81, 340);

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        MENUS.register(bus);
        NeoForge.EVENT_BUS.addListener(CallingCards::decorate);
    }

    private static final class Card extends Item {
        Card() { super(com.hp.thermalshockreforged.ModRegistration.item().stacksTo(1).rarity(Rarity.EPIC)); }
        @Override public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
            lines.accept(Component.translatable(getDescriptionId() + ".description_0"));
        }
        @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (this != BLANK.get() || level.getEntitiesOfClass(ConciergeEntity.class, AABB.ofSize(player.position(), 4, 4, 4), ConciergeEntity::isAlive).isEmpty())
                return InteractionResult.PASS;
            if (player instanceof ServerPlayer server) {
                var entry = server.level().getServer().getAdvancements().get(id("blasphemy_4"));
                if (entry != null && server.getAdvancements().getOrStartProgress(entry).isDone()) {
                    level.playSound(null, player.blockPosition(), SoundEvents.VILLAGER_WORK_LIBRARIAN, SoundSource.NEUTRAL, 1, 1);
                    return InteractionResult.SUCCESS.heldItemTransformedTo(new ItemStack(SIGNED.get()));
                }
                server.sendOverlayMessage(Component.translatable("message.thermal_shock_reforged.unfinished_errands"));
            }
            return InteractionResult.SUCCESS;
        }
    }

    private static DeferredHolder<MenuType<?>, MenuType<MoveMenu>> menu(String path, boolean done) {
        return MENUS.register(path, () -> IMenuTypeExtension.create((id, inventory, buf) -> new MoveMenu(id, inventory, buf.readBlockPos(), done)));
    }

    public static void open(ServerPlayer player, BlockPos pos, boolean done) {
        player.openMenu(new MenuProvider() {
            @Override public Component getDisplayName() {
                return Component.translatable(done ? "gui.thermal_shock_reforged.concierge_card_move.label_concierge" : "gui.thermal_shock_reforged.calling_card_warn.label_header");
            }
            @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player owner) { return new MoveMenu(id, inv, pos, done); }
        }, buf -> buf.writeBlockPos(pos));
    }

    public static final class MoveMenu extends AbstractContainerMenu {
        public final boolean done;
        private final Player owner;
        private final BlockPos pos;
        private final Level level;

        private MoveMenu(int id, Inventory inv, BlockPos anchor, boolean done) {
            super((done ? MOVED : WARN).get(), id);
            this.done = done;
            this.pos = anchor.immutable();
            owner = inv.player;
            level = owner.level();
        }
        @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
        @Override public boolean stillValid(Player player) {
            return player == owner && player.isAlive() && player.level() == level && player.distanceToSqr(pos.getCenter()) <= 64
                    && (done || level.getBlockState(pos).is(NativeDecorContent.MANTLESTONE_DOORMAT.get()));
        }
        @Override public boolean clickMenuButton(Player player, int button) {
            if (!(player instanceof ServerPlayer server) || player.containerMenu != this || !stillValid(player)) return false;
            if (button == 0) {
                if (!done) player.sendOverlayMessage(Component.translatable("message.thermal_shock_reforged.move_cancelled"));
                player.closeContainer();
                return true;
            }
            if (button != 1 || done || !player.getMainHandItem().is(SIGNED.get()) || !level.dimension().equals(LoqendiaContent.DIMENSION)) return false;
            ServerLevel world = server.level();
            WorldProgressData progress = WorldProgressData.get(world);
            if (progress.conciergeMoved() || !world.mayInteract(player, pos)) return false;
            Direction face = world.getBlockState(pos).getValue(BlockStateProperties.FACING);
            if (face != Direction.NORTH && face != Direction.SOUTH) return false;
            boolean north = face == Direction.NORTH;
            BlockPos origin = pos.offset(-3, 0, north ? -6 : 0);
            var house = world.getStructureManager().get(id(north ? "right_home_concierge" : "left_home_concierge"));
            var tree = world.getStructureManager().get(id("shalespring_conc_tree"));
            if (house.isEmpty() || tree.isEmpty()) return false;
            if (!house.get().placeInWorld(world, origin, origin, new StructurePlaceSettings().setIgnoreEntities(false), world.getRandom(), 3)) return false;
            progress.startConciergeMove(pos);
            player.getMainHandItem().shrink(1);
            world.sendParticles(ParticleTypes.POOF, pos.getX(), pos.getY(), pos.getZ(), 50, 3, 3, 3, .1);
            world.playSound(null, pos, SoundEvents.CHERRY_WOOD_PLACE, SoundSource.NEUTRAL, 1, 1);
            for (var npc : world.getEntitiesOfClass(ShutterbugEntity.class, new AABB(pos).inflate(32))) npc.movedConcierge();
            LarvaeContent.LARVAE.get().spawn(world, LARVAE, EntitySpawnReason.MOB_SUMMONED);
            WinterContent.award(server, "calling_card_get");
            player.sendOverlayMessage(Component.translatable("message.thermal_shock_reforged.move_complete"));
            open(server, pos, true);
            return true;
        }
    }

    private static Block block(String name) { return BuiltInRegistries.BLOCK.getValue(id(name)); }

    // 每刻只遍历一部分，存档保存下一处位置，重启后继续。
    private static void decorate(ServerTickEvent.Post event) {
        ServerLevel world = event.getServer().getLevel(LoqendiaContent.DIMENSION);
        if (world == null) return;
        var progress = WorldProgressData.get(world);
        int start = progress.decorationCursor();
        if (start < 0) return;
        int size = 95 * 95 * 47;
        int stop = Math.min(start + 4096, size);
        BlockPos origin = progress.decorationCenter();
        Block lamp = block("shale_lamp"), grass = block("loque_grass"), leaves = block("loque_leaves");
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int i = start; i < stop; i++) {
            cursor.set(origin.getX() + i / 95 % 95 - 47, origin.getY() + i / 9025 - 23, origin.getZ() + i % 95 - 47);
            var state = world.getBlockState(cursor);
            Block replacement;
            if (state.is(lamp)) replacement = block("spooky_shale_lamp");
            else if (state.is(grass)) replacement = block("vermillion_roots");
            else if (state.is(leaves) && world.getRandom().nextDouble() < .3) replacement = block("flowering_loque_leaves");
            else continue;
            world.setBlock(cursor, replacement.withPropertiesOf(state), 3);
        }
        if (stop == size) {
            world.getStructureManager().get(id("shalespring_conc_tree")).ifPresent(tree ->
                    tree.placeInWorld(world, TREE, TREE, new StructurePlaceSettings().setIgnoreEntities(false), world.getRandom(), 3));
        }
        progress.decorationCursor(stop == size ? -1 : stop);
    }
}

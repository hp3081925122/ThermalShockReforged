package com.hp.thermalshockreforged.content.doors;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;



import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

public final class SpecialDoorBlockEntity extends com.hp.thermalshockreforged.backport.SidedContainer implements WorldlyContainer, IAnimatable {
    private static final int[] SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8};
    private NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);
    private String previousAnimation = "0";
    private int previousBlockState;
    private final IItemHandler[] handlers = java.util.Arrays.stream(Direction.values()).map(side -> new SidedInvWrapper(this, side)).toArray(IItemHandler[]::new);

    public final DoorKind kind;
    public SpecialDoorBlockEntity(DoorKind kind, BlockPos position, BlockState state) {
        super(SpecialDoorsContent.entity(kind), position, state);
        this.kind = kind;
        previousBlockState = state.getValue(SpecialDoorBlock.BLOCKSTATE);
    }

    public IItemHandler itemHandler(Direction side) { return side == null ? null : handlers[side.ordinal()]; }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (!tag.contains("NeoForgeData", 10) && tag.contains("ForgeData", 10)) getPersistentData().merge(tag.getCompound("ForgeData"));
        items = NonNullList.withSize(9, ItemStack.EMPTY);
        if (!tryLoadLootTable(tag)) ContainerHelper.loadAllItems(tag, items);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!trySaveLootTable(tag)) ContainerHelper.saveAllItems(tag, items);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }

    @Override
    public int getContainerSize() { return 9; }

    @Override
    protected Component getDefaultName() { return Component.translatable("block.thermal_shock_reforged." + kind.id); }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) { return new ChestMenu(MenuType.GENERIC_9x1, id, inventory, this, 1); }

    @Override
    protected NonNullList<ItemStack> getItems() { return items; }

    @Override
    protected void setItems(NonNullList<ItemStack> stacks) { items = stacks; }

    @Override
    public int[] getSlotsForFace(Direction side) { return SLOTS.clone(); }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) { return true; }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return true; }
    @Override
    public void registerControllers(AnimationData controllers) {
        controllers.addAnimationController(new ClipController<>(this, "controller", 0, state -> {
            int current = getBlockState().getValue(SpecialDoorBlock.BLOCKSTATE);
            if (previousBlockState != current) {
                state.getController().markNeedsReload();
                previousBlockState = current;
                return PlayState.STOP;
            }
            return getBlockState().getValue(SpecialDoorBlock.ANIMATION) == 0 ? ClipController.play(state, new AnimationBuilder().loop("0")) : PlayState.STOP;
        }));
        controllers.addAnimationController(new ClipController<>(this, "procedurecontroller", 0, state -> {
            String requested = Integer.toString(getBlockState().getValue(SpecialDoorBlock.ANIMATION));
            if ((!requested.equals("0") && state.getController().getAnimationState() == software.bernie.geckolib3.core.AnimationState.Stopped)
                    || (!requested.equals(previousAnimation) && !requested.equals("0"))) {
                if (!requested.equals(previousAnimation)) state.getController().markNeedsReload();
                state.getController().setAnimation(new AnimationBuilder().playOnce(requested));
                if (state.getController().getAnimationState() == software.bernie.geckolib3.core.AnimationState.Stopped) {
                    if (level != null) level.setBlock(worldPosition, getBlockState().setValue(SpecialDoorBlock.ANIMATION, 0), 3);
                    state.getController().markNeedsReload();
                }
            } else if (requested.equals("0")) {
                previousAnimation = "0";
                return PlayState.STOP;
            }
            previousAnimation = requested;
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimationFactory getFactory() { return animations; }
}

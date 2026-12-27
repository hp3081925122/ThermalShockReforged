package com.hp.thermalshockreforged.entity.fauna.block;

import com.hp.thermalshockreforged.animation.ClipController;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import com.hp.thermalshockreforged.entity.fauna.FaunaEntities;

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

public final class CauldronOfTrilobiteBlockEntity extends com.hp.thermalshockreforged.backport.SidedContainer implements WorldlyContainer, IAnimatable {
    private static final int[] SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8};
    private NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);
    private int animationAge;
    private final AnimationFactory animations = GeckoLibUtil.createFactory(this);

    public CauldronOfTrilobiteBlockEntity(BlockPos position, BlockState state) {
        super(FaunaEntities.CAULDRON_ENTITY.get(), position, state);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        animationAge = Math.max(0, Math.min(40, tag.getInt("AnimationAge")));
        items = NonNullList.withSize(9, ItemStack.EMPTY);
        if (!tryLoadLootTable(tag)) ContainerHelper.loadAllItems(tag, items);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("AnimationAge", animationAge);
        if (!trySaveLootTable(tag)) ContainerHelper.saveAllItems(tag, items);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }

    @Override
    public int getContainerSize() { return 9; }

    @Override
    protected Component getDefaultName() { return Component.translatable("block.thermal_shock_reforged.cauldron_of_trilobite"); }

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
    public void animationTick() {
        if (getBlockState().getValue(CauldronOfTrilobiteBlock.ANIMATION) == 0) {
            animationAge = 0;
            return;
        }
        animationAge++;
        setChanged();
        if (animationAge >= 40 && level != null) {
            animationAge = 0;
            level.setBlock(worldPosition, getBlockState().setValue(CauldronOfTrilobiteBlock.ANIMATION, 0), 3);
        }
    }

    @Override
    public void registerControllers(AnimationData controllers) {
        controllers.addAnimationController(new ClipController<>(this, "controller", 0, state -> getBlockState().getValue(CauldronOfTrilobiteBlock.ANIMATION) == 0 ? ClipController.play(state, new AnimationBuilder().loop("0")) : PlayState.STOP));
        controllers.addAnimationController(new ClipController<>(this, "procedurecontroller", 0, state -> {
            if (getBlockState().getValue(CauldronOfTrilobiteBlock.ANIMATION) == 0) return PlayState.STOP;
            if (state.getController().getCurrentAnimation() != null && "1".equals(state.getController().getCurrentAnimation().animationName) && state.getController().getAnimationState() == software.bernie.geckolib3.core.AnimationState.Stopped) {
                if (level != null && !level.isClientSide) level.setBlock(worldPosition, getBlockState().setValue(CauldronOfTrilobiteBlock.ANIMATION, 0), 3);
                return PlayState.STOP;
            }
            return ClipController.play(state, new AnimationBuilder().playOnce("1"));
        }));
    }

    @Override
    public AnimationFactory getFactory() { return animations; }
}

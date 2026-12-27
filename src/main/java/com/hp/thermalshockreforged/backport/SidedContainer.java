package com.hp.thermalshockreforged.backport;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import java.util.EnumMap;

public abstract class SidedContainer extends RandomizableContainerBlockEntity implements WorldlyContainer {
    private final EnumMap<Direction, LazyOptional<IItemHandler>> ports = new EnumMap<>(Direction.class);

    protected SidedContainer(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler itemHandler(Direction side) {
        return side == null ? null : new SidedInvWrapper(this, side);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (cap != ForgeCapabilities.ITEM_HANDLER) return super.getCapability(cap, side);
        if (side == null || isRemoved()) return LazyOptional.empty();
        return ports.computeIfAbsent(side, key -> LazyOptional.of(() -> itemHandler(key))).cast();
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        ports.values().forEach(LazyOptional::invalidate);
        ports.clear();
    }
}

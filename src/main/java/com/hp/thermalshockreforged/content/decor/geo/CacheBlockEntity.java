package com.hp.thermalshockreforged.content.decor.geo;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

public final class CacheBlockEntity extends GeoDecorBlockEntity {
    private boolean consumed;
    public CacheBlockEntity(GeoDecorKind kind, BlockPos pos, BlockState state) { super(kind, pos, state); }
    boolean claim() { if (consumed) return false; consumed = true; setChanged(); return true; }
    void release() { consumed = false; setChanged(); }
    @Override public void load(CompoundTag tag) { super.load(tag); consumed = tag.getBoolean("CacheConsumed") || tag.getBoolean("EnchantedCacheConsumed"); }
    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); tag.putBoolean("CacheConsumed", consumed); }
}

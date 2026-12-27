package com.hp.thermalshockreforged.content.weatherutility;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class PurifierBlockEntity extends BlockEntity {
    private UUID pulse;
    public PurifierBlockEntity(BlockPos pos, BlockState state) { super(WeatherUtilityContent.PURIFIER_ENTITY.get(), pos, state); }
    boolean activated() { return pulse != null; }
    void assign(UUID id) { pulse = id; setChanged(); }
    boolean owns(UUID id) { return id.equals(pulse); }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        pulse = tag.hasUUID("PurifierPulse") ? tag.getUUID("PurifierPulse") : null;
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (pulse != null) tag.putUUID("PurifierPulse", pulse);
    }
}

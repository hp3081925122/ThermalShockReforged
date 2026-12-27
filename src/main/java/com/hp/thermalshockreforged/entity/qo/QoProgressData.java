package com.hp.thermalshockreforged.entity.qo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class QoProgressData extends SavedData {
    private double contacts;
    public static QoProgressData get(ServerLevel level) { return level.getServer().overworld().getDataStorage().computeIfAbsent(QoProgressData::load, QoProgressData::new, "thermal_shock_reforged_qo_progress"); }
    public double contacts() { return contacts; }
    public void advance() { contacts++; setDirty(); }
    private static QoProgressData load(CompoundTag tag) {
        var data = new QoProgressData(); double value = tag.getDouble("NPCiceArtifact"); data.contacts = Double.isFinite(value) && value >= 0 ? value : 0; return data;
    }
    @Override public CompoundTag save(CompoundTag tag) { tag.putDouble("NPCiceArtifact", contacts); return tag; }
}

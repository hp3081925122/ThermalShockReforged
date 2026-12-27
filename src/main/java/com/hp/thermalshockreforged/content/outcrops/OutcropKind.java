package com.hp.thermalshockreforged.content.outcrops;

import net.minecraft.world.level.material.MaterialColor;

public enum OutcropKind {
    MALACHITE("malachite_outcrop", 1, MaterialColor.COLOR_GREEN),
    BISMUTH("bismuth_outcrop", 2, MaterialColor.METAL);
    public final String id;
    public final int oreChoice;
    public final MaterialColor mapColor;
    OutcropKind(String id, int oreChoice, MaterialColor mapColor) { this.id = id; this.oreChoice = oreChoice; this.mapColor = mapColor; }
}

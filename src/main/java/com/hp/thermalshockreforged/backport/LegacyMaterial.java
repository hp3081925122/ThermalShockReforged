package com.hp.thermalshockreforged.backport;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.material.PushReaction;

public final class LegacyMaterial {
    private static final Map<Material, NoteBlockInstrument> INSTRUMENTS = new IdentityHashMap<>();

    public static Material of(NoteBlockInstrument instrument, PushReaction reaction, boolean flammable,
                              boolean replaceable, boolean noCollision, boolean forceSolid, boolean forceNonSolid) {
        boolean solid = forceSolid || (!forceNonSolid && !noCollision);
        Material material = new Material(MaterialColor.NONE, false, solid, !noCollision, solid, flammable, replaceable, reaction);
        INSTRUMENTS.put(material, instrument);
        return material;
    }

    public static NoteBlockInstrument instrument(Material material) { return INSTRUMENTS.get(material); }
}

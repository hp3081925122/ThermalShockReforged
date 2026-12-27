package com.hp.thermalshockreforged.backport;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.registries.ForgeRegistries;

public final class BackportSounds {
    public static final SoundEvent SILENT = new SoundEvent(new ResourceLocation("thermal_shock_reforged", "silent"));
    public static final SoundType EMPTY = new SoundType(0, 1, SILENT, SILENT, SILENT, SILENT, SILENT);
    public static final SoundType DECORATED_POT = type("decorated_pot");
    public static final SoundType CHISELED_BOOKSHELF = type("chiseled_bookshelf");
    public static final SoundType SUSPICIOUS_GRAVEL = type("suspicious_gravel");

    public static SoundEvent get(String path) {
        return java.util.Objects.requireNonNull(ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(com.hp.thermalshockreforged.ThermalShockReforged.MOD_ID, "block." + path)), path);
    }

    private static SoundType type(String name) {
        return new DeferredSoundType(1, 1, () -> get(name + ".break"), () -> get(name + ".step"),
                () -> get(name + ".place"), () -> get(name + ".hit"), () -> get(name + ".fall"));
    }
}

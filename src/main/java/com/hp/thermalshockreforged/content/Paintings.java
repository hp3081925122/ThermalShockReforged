package com.hp.thermalshockreforged.content;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class Paintings {
    private static final DeferredRegister<PaintingVariant> PAINTINGS =
            DeferredRegister.create(ForgeRegistries.PAINTING_VARIANTS, ThermalShockReforged.MOD_ID);

    public static void register(IEventBus bus) {
        PAINTINGS.register("cable_canopy", () -> new PaintingVariant(48, 32));
        PAINTINGS.register("cd_painting", () -> new PaintingVariant(128, 64));
        PAINTINGS.register("cryonic_exile", () -> new PaintingVariant(48, 32));
        PAINTINGS.register("flowergirl", () -> new PaintingVariant(112, 144));
        PAINTINGS.register("kiosk_sign", () -> new PaintingVariant(48, 16));
        PAINTINGS.register("loqendian_gothic", () -> new PaintingVariant(32, 48));
        PAINTINGS.register("loqendias_deep_dark", () -> new PaintingVariant(64, 48));
        PAINTINGS.register("megacomplex_waterways", () -> new PaintingVariant(48, 32));
        PAINTINGS.register("primordialis_painting", () -> new PaintingVariant(128, 64));
        PAINTINGS.register("pylon_painting", () -> new PaintingVariant(64, 32));
        PAINTINGS.register("showcase_painting", () -> new PaintingVariant(64, 32));
        PAINTINGS.register("snowy_night_painting", () -> new PaintingVariant(64, 32));
        PAINTINGS.register("solarium", () -> new PaintingVariant(48, 32));
        PAINTINGS.register("starfall_valley", () -> new PaintingVariant(48, 32));
        PAINTINGS.register("sulphur_tundra", () -> new PaintingVariant(48, 32));
        PAINTINGS.register("therm_painting", () -> new PaintingVariant(32, 32));
        PAINTINGS.register("valley_of_gears", () -> new PaintingVariant(48, 32));
        PAINTINGS.register(bus);
    }
}

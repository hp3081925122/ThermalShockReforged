package com.hp.thermalshockreforged.world;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.ModGameRules;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

public final class ShalespringGeneration {
    private static final ResourceLocation ARRIVAL = new ResourceLocation(ThermalShockReforged.MOD_ID, "loqendia_get");
    private static final ResourceLocation TEMPLATE = new ResourceLocation(ThermalShockReforged.MOD_ID, "shalespring_august");
    private static final BlockPos ORIGIN = new BlockPos(316, 53, 299);

    private ShalespringGeneration() { }
    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(ShalespringGeneration::advancement);
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> arrived(event));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> arrived(event));
        ThermalShockReforged.LOGGER.debug("Registered Shalespring generation listener for AdvancementEarnEvent: advancement={}", ARRIVAL);
    }
    private static void advancement(AdvancementEvent.AdvancementEarnEvent event) {
        if (!ARRIVAL.equals(event.getAdvancement().getId()) || !(event.getEntity().getLevel() instanceof ServerLevel level)) return;
        ensureGenerated(level);
    }
    private static void arrived(PlayerEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel level = player.getLevel();
        if (!level.dimension().equals(LoqendiaContent.DIMENSION)) return;
        var advancement = player.server.getAdvancements().getAdvancement(ARRIVAL);
        if (advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone()) ensureGenerated(level);
    }
    public static boolean ensureGenerated(ServerLevel level) {
        if (!level.dimension().equals(LoqendiaContent.DIMENSION) || !level.getGameRules().getBoolean(ModGameRules.LOQENDIA_GENERATE_SPECIAL_STRUCTURES)) return false;
        WorldProgressData progress = WorldProgressData.get(level);
        if (progress.shalespringExists()) return true;
        if (!progress.beginShalespringPlacement()) return false;
        boolean placed = false;
        try {
            var template = level.getStructureManager().get(TEMPLATE);
            if (template.isEmpty()) {
                ThermalShockReforged.LOGGER.error("Shalespring template is missing: template={}, dimension={}", TEMPLATE, level.dimension().location());
                return false;
            }
            ThermalShockReforged.LOGGER.debug("Placing full Shalespring template: position={}, dimension={}", ORIGIN, level.dimension().location());
            placed = template.get().placeInWorld(level, ORIGIN, ORIGIN,
                    new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setIgnoreEntities(false), level.random, 3);
            if (placed) ThermalShockReforged.LOGGER.debug("Shalespring placement completed: position={}, dimension={}", ORIGIN, level.dimension().location());
            else ThermalShockReforged.LOGGER.error("Shalespring placement failed: position={}, dimension={}", ORIGIN, level.dimension().location());
        } finally {
            progress.finishShalespringPlacement(placed);
        }
        return placed;
    }
}

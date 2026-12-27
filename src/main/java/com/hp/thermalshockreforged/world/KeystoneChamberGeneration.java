package com.hp.thermalshockreforged.world;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.ModGameRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;

public final class KeystoneChamberGeneration {
    private static final ResourceLocation ARRIVAL = new ResourceLocation(ThermalShockReforged.MOD_ID, "loqendia_get");
    private static final ResourceLocation TEMPLATE = new ResourceLocation(ThermalShockReforged.MOD_ID, "keystonerubicon");
    private static final ResourceLocation WINDCHIME = new ResourceLocation(ThermalShockReforged.MOD_ID, "windchime");
    private static final BlockPos ORIGIN = new BlockPos(1333, 133, 1333);
    private KeystoneChamberGeneration() { }
    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(KeystoneChamberGeneration::wakeUp);
        MinecraftForge.EVENT_BUS.addListener(KeystoneChamberGeneration::endTick);
        MinecraftForge.EVENT_BUS.addListener(KeystoneChamberGeneration::playerTick);
    }
    private static void wakeUp(PlayerWakeUpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel level = player.getLevel();
        if (!level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)
                || !level.getGameRules().getBoolean(ModGameRules.LOQENDIA_GENERATE_SPECIAL_STRUCTURES)) return;
        var advancement = player.server.getAdvancements().getAdvancement(ARRIVAL);
        if (advancement == null) {
            ThermalShockReforged.LOGGER.warn("Keystone chamber arrival advancement is missing: {}", ARRIVAL);
            return;
        }
        if (player.getAdvancements().getOrStartProgress(advancement).isDone()) return;
        WorldProgressData progress = WorldProgressData.get(level);
        if (!progress.beginKeystonePlacement()) return;
        BlockPos noticeAnchor = player.blockPosition().immutable();
        boolean placed = false;
        try {
            var template = level.getStructureManager().get(TEMPLATE);
            if (template.isEmpty()) {
                ThermalShockReforged.LOGGER.error("Keystone chamber template is missing: template={}, dimension={}", TEMPLATE, level.dimension().location());
                return;
            }
            ThermalShockReforged.LOGGER.debug("Placing full Keystone chamber: position={}, dimension={}", ORIGIN, level.dimension().location());
            placed = template.get().placeInWorld(level, ORIGIN, ORIGIN,
                    new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setIgnoreEntities(false), level.random, 3);
            if (placed) ThermalShockReforged.LOGGER.debug("Keystone chamber placement completed: position={}, dimension={}", ORIGIN, level.dimension().location());
            else ThermalShockReforged.LOGGER.error("Keystone chamber placement failed: position={}, dimension={}", ORIGIN, level.dimension().location());
        } finally {
            progress.finishKeystonePlacement(placed, level.dimension().location(), noticeAnchor);
        }
    }
    private static void endTick(ServerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        var server = event.getServer();
        WorldProgressData progress = WorldProgressData.forGeneration(server.overworld());
        int elapsed = progress.advanceKeystoneNotice();
        if (elapsed == 100) {
            server.getPlayerList().broadcastSystemMessage(Component.translatable("message.thermal_shock_reforged.keystone.gift"), false);
            var dimension = progress.keystoneNoticeDimension();
            ServerLevel level = dimension == null ? null : server.getLevel(ResourceKey.create(Registry.DIMENSION_REGISTRY, dimension));
            if (level != null) {
                var sound = Registry.SOUND_EVENT.get(WINDCHIME);
                int repetitions = level.players().size();
                for (int i = 0; i < repetitions; i++) level.playSound(null, progress.keystoneNoticeAnchor(), sound, SoundSource.NEUTRAL, 1, 1);
            }
        } else if (elapsed == 145) {
            server.getPlayerList().broadcastSystemMessage(Component.translatable("message.thermal_shock_reforged.keystone.invitation"), false);
        }
    }
    private static void playerTick(PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        ServerLevel level = player.getLevel();
        WorldProgressData progress = WorldProgressData.get(level);
        var dimension = progress.keystoneNoticeDimension();
        if (dimension == null || !dimension.equals(level.dimension().location()) || !progress.keystoneNoticeComplete() || player.blockPosition().distSqr(ORIGIN) > 48 * 48) return;
        if (progress.markKeystonePuzzleHintShown()) player.displayClientMessage(Component.translatable("message.thermal_shock_reforged.keystone.puzzle_buttons"), false);
    }
}

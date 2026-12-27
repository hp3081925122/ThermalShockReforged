package com.hp.thermalshockreforged.mixin;

import com.hp.thermalshockreforged.backport.LegacyStructureBlocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkSerializer.class)
abstract class LegacyChunkMixin {
    @Inject(method = "read", at = @At("HEAD"))
    private static void thermalShockReforged$beforeRead(ServerLevel level, PoiManager poi, ChunkPos pos,
            CompoundTag data, CallbackInfoReturnable<ProtoChunk> result) {
        LegacyStructureBlocks.convert(data);
    }
}

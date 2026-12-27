package com.hp.thermalshockreforged.mixin;

import com.hp.thermalshockreforged.backport.LegacyMaterial;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoteBlockInstrument.class)
abstract class InstrumentMixin {
    @Inject(method = "byState", at = @At("HEAD"), cancellable = true)
    private static void thermalShockReforged$instrument(BlockState state, CallbackInfoReturnable<NoteBlockInstrument> callback) {
        NoteBlockInstrument instrument = LegacyMaterial.instrument(state.getMaterial());
        if (instrument != null) callback.setReturnValue(instrument);
    }
}

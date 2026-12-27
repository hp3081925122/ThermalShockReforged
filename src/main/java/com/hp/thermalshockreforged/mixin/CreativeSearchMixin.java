package com.hp.thermalshockreforged.mixin;

import com.hp.thermalshockreforged.content.creative.CreativeTabsContent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
abstract class CreativeSearchMixin {
    @Inject(method = "allowedIn", at = @At("HEAD"), cancellable = true)
    private void thermalShockReforged$search(CreativeModeTab tab, CallbackInfoReturnable<Boolean> result) {
        if (tab == CreativeModeTab.TAB_SEARCH && CreativeTabsContent.searchable((Item) (Object) this)) {
            result.setReturnValue(true);
        }
    }
}

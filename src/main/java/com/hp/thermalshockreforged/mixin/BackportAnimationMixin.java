package com.hp.thermalshockreforged.mixin;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib3.resource.GeckoLibCache;

@Mixin(value = GeckoLibCache.class, remap = false)
abstract class BackportAnimationMixin {
    // 仅当整合包中存在对应资源时过滤，避免 GeckoLib 误读其他模组的非骨骼动画。
    @Inject(method = "lambda$loadResources$3", at = @At("HEAD"), cancellable = true)
    private static void thermalShockReforged$filter(ResourceLocation id, CallbackInfoReturnable<Boolean> result) {
        boolean foreign = switch (id.getNamespace()) {
            case "onetwenty" -> id.getPath().equals("animations/sniffer.json") || id.getPath().equals("animations/camel.json");
            case "onetwentyone" -> switch (id.getPath()) {
                case "animations/armadillo.json", "animations/breeze.json", "animations/camel.json",
                        "animations/copper_golem.json", "animations/creaking.json" -> true;
                default -> false;
            };
            default -> false;
        };
        if (foreign) {
            com.hp.thermalshockreforged.ThermalShockReforged.LOGGER.debug("Leaving {} to its backport animation loader", id);
            result.setReturnValue(false);
        }
    }
}

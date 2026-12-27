package com.hp.thermalshockreforged.mixin;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib3.file.AnimationFileLoader;

@Mixin(value = AnimationFileLoader.class, remap = false)
abstract class GeckoArmorAnimationMixin {
    // 3.1.40 会把正弦参数开头的正号当成二元加法，导致整条旋转轨道被丢弃。
    // 只修正自带护甲的两个原始表达式，资源包已修改的关键帧保持原样。
    @Inject(method = "loadFile", at = @At("RETURN"), require = 0)
    private void thermalShockReforged$fixArmorRotation(ResourceLocation id, ResourceManager manager,
                                                       CallbackInfoReturnable<JsonObject> result) {
        if (!"geckolib3".equals(id.getNamespace()) || !"animations/geckoarmor.animation.json".equals(id.getPath())) return;
        var file = result.getReturnValue();
        if (file == null || !(file.get("animations") instanceof JsonObject animations)
                || !(animations.get("animation.gecko_armor.animate") instanceof JsonObject armor)
                || !(armor.get("bones") instanceof JsonObject bones)) return;

        for (String bone : new String[]{"r_finger_2", "r_finger_5"}) {
            if (!(bones.get(bone) instanceof JsonObject finger)
                    || !(finger.get("rotation") instanceof JsonObject rotation)
                    || !(rotation.get("vector") instanceof JsonArray vector) || vector.size() != 3
                    || !(vector.get(2) instanceof JsonPrimitive z) || !z.isString()) continue;
            String original = bone.equals("r_finger_2") ? "-10+math.sin(+query.anim_time*180)*10"
                    : "10+math.sin(+query.anim_time*180)*-10";
            if (!original.equals(z.getAsString())) continue;
            vector.set(2, new JsonPrimitive(original.replace("sin(+", "sin(")));
            ThermalShockReforged.LOGGER.debug("Normalized GeckoLib armor rotation: resource={}, bone={}", id, bone);
        }
    }
}

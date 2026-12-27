package com.hp.thermalshockreforged.mixin;

import java.util.List;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StructureTemplate.class)
abstract class StructureAnchorMixin {
    // Forge 已在此处完成旋转、镜像和位移，原模板的挂点不能继续使用制作时的世界坐标。
    @Inject(method = "processEntityInfos", at = @At("RETURN"), remap = false)
    private static void thermalShockReforged$relocate(CallbackInfoReturnable<List<StructureTemplate.StructureEntityInfo>> result) {
        var entities = result.getReturnValue();
        for (int i = 0; i < entities.size(); i++) {
            var info = entities.get(i);
            if (info.nbt == null || !info.nbt.getBoolean("thermal_shock_reforged:anchor")) continue;
            var tag = info.nbt.copy();
            tag.remove("thermal_shock_reforged:anchor");
            tag.putInt("TileX", info.blockPos.getX());
            tag.putInt("TileY", info.blockPos.getY());
            tag.putInt("TileZ", info.blockPos.getZ());
            entities.set(i, new StructureTemplate.StructureEntityInfo(info.pos, info.blockPos, tag));
        }
    }
}

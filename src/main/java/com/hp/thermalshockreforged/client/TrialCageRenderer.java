package com.hp.thermalshockreforged.client;

import com.hp.thermalshockreforged.content.trial.TrialCage;
import com.hp.thermalshockreforged.content.trial.TrialContent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;

final class TrialCageRenderer implements BlockEntityRenderer<TrialCage> {
    private final EntityRenderDispatcher renderer;

    static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TrialContent.TILE.get(), TrialCageRenderer::new);
        event.registerEntityRenderer(TrialContent.DROP.get(), context -> new ThrownItemRenderer<>(context, 1, true));
    }

    private TrialCageRenderer(BlockEntityRendererProvider.Context context) {
        renderer = context.getEntityRenderer();
    }

    @Override public void render(TrialCage cage, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var mob = cage.displayMob();
        if (mob == null) return;
        float scale = .53125F / Math.max(1F, Math.max(mob.getBbWidth(), mob.getBbHeight()));
        pose.pushPose();
        try {
            pose.translate(.5, .4, .5);
            pose.mulPose(Vector3f.YP.rotationDegrees((float)cage.angle(partial) * 10));
            pose.translate(0, -.2, 0);
            pose.mulPose(Vector3f.XP.rotationDegrees(-30));
            pose.scale(scale, scale, scale);
            renderer.render(mob, 0, 0, 0, 0, partial, pose, buffers, light);
        } finally {
            pose.popPose();
        }
    }
}

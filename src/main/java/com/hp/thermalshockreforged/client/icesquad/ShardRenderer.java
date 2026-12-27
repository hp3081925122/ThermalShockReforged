package com.hp.thermalshockreforged.client.icesquad;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.icesquad.IceSquadProjectileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class ShardRenderer extends EntityRenderer<IceSquadProjectileEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/particle/lod_shard.png");
    private static final float LENGTH = .5F;

    ShardRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0;
    }

    @Override public void render(IceSquadProjectileEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Vector3f.YP.rotationDegrees(Mth.lerp(partialTick, entity.yRotO, entity.getYRot()) - 90));
        pose.mulPose(Vector3f.ZP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
        PoseStack.Pose last = pose.last();
        vertex(consumer, last, -LENGTH, -LENGTH, 0, 0, 1);
        vertex(consumer, last, LENGTH, -LENGTH, 0, 0, 0);
        vertex(consumer, last, LENGTH, LENGTH, 0, 1, 0);
        vertex(consumer, last, -LENGTH, LENGTH, 0, 1, 1);
        vertex(consumer, last, -LENGTH, 0, -LENGTH, 0, 1);
        vertex(consumer, last, LENGTH, 0, -LENGTH, 0, 0);
        vertex(consumer, last, LENGTH, 0, LENGTH, 1, 0);
        vertex(consumer, last, -LENGTH, 0, LENGTH, 1, 1);
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v) {
        consumer.vertex(pose.pose(), x, y, z).color(1F, 1F, 1F, 1F).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0, 1, 0).endVertex();
    }

    @Override public ResourceLocation getTextureLocation(IceSquadProjectileEntity entity) { return TEXTURE; }
}

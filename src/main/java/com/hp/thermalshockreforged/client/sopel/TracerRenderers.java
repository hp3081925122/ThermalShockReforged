package com.hp.thermalshockreforged.client.sopel;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.entity.sopel.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class TracerRenderers {
    private static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(ThermalShockReforged.MOD_ID, "model_tale_orb"), "main");
    private TracerRenderers() { }
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SopelEntityContent.TRACER.get(), context -> new Renderer<>(context, "mover_orb_trans"));
        event.registerEntityRenderer(SopelEntityContent.SPEEDY.get(), context -> new Renderer<>(context, "stopper_orb_trans"));
    }
    private static final class TaleOrbModel<T extends Entity> extends EntityModel<T> {
        private final ModelPart head;
        private TaleOrbModel(ModelPart root) { head = root.getChild("head"); }
        @Override public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) { head.xRot = ageInTicks / 20; }
        @Override public void renderToBuffer(PoseStack pose, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) { head.render(pose, vertices, light, overlay, red, green, blue, alpha); }
    }
    private static final class Renderer<T extends TracerOrbEntity> extends MobRenderer<T, TaleOrbModel<T>> {
        private final ResourceLocation texture;
        private Renderer(EntityRendererProvider.Context context, String texture) {
            super(context, new TaleOrbModel<>(context.bakeLayer(LAYER)), 0);
            this.texture = new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/entities/" + texture + ".png");
            addLayer(new Eyes(this, this.texture));
        }
        @Override protected void scale(T entity, PoseStack pose, float partialTick) { pose.scale(.7F, .7F, .7F); }
        @Override public ResourceLocation getTextureLocation(T entity) { return texture; }
        @Override protected boolean isBodyVisible(T entity) { return false; }
    }
    private static final class Eyes<T extends TracerOrbEntity> extends RenderLayer<T, TaleOrbModel<T>> {
        private final ResourceLocation texture;
        private Eyes(RenderLayerParent<T, TaleOrbModel<T>> parent, ResourceLocation texture) { super(parent); this.texture = texture; }
        @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            VertexConsumer vertices = buffers.getBuffer(RenderType.eyes(texture));
            getParentModel().renderToBuffer(pose, vertices, light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
        }
    }
}

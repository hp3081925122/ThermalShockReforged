package com.hp.thermalshockreforged.gametest;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import org.joml.Quaternionf;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.ScreenEvent;
import com.mojang.math.Matrix4f;

@EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, value = Dist.CLIENT)
public final class WikiIconExporter {
    private static boolean done;
    private static boolean entitiesDone;
    private static int frames;

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post event) {
        String keys = System.getProperty("tsr.wikiIcons");
        if (done || keys == null || keys.isBlank() || !(event.getScreen() instanceof TitleScreen)) return;
        done = true;
        Minecraft mc = Minecraft.getInstance();
        Path dir = Path.of(System.getProperty("tsr.wikiIconDir", "D:/AI临时文件/icons_render"));
        int ok = 0;
        int fail = 0;
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            ThermalShockReforged.LOGGER.error("Wiki icon export cannot create directory {}", dir, e);
            return;
        }
        for (String key : keys.split(",")) {
            String path = key.trim();
            if (path.isEmpty()) continue;
            var item = Registry.ITEM.get(new ResourceLocation(ThermalShockReforged.MOD_ID, path));
            ItemStack stack = new ItemStack(item);
            if (stack.isEmpty()) {
                ThermalShockReforged.LOGGER.warn("Wiki icon export skipped unknown item {}", path);
                fail++;
                continue;
            }
            float rotY = 0;
            for (String rot : System.getProperty("tsr.wikiIconRotY", "").split(",")) {
                String[] pair = rot.split(":");
                if (pair.length == 2 && pair[0].trim().equals(path)) rotY = Float.parseFloat(pair[1].trim());
            }
            try {
                render(mc, stack, rotY, dir.resolve(path + "_raw.png"));
                ok++;
            } catch (Throwable t) {
                fail++;
                ThermalShockReforged.LOGGER.error("Wiki icon export failed for {}", path, t);
            }
        }
        ThermalShockReforged.LOGGER.info("Wiki icon export finished: {} images written, {} failures, directory {}", ok, fail, dir);
        if (Boolean.parseBoolean(System.getProperty("tsr.wikiIconsQuit", "true"))) mc.stop();
    }

    @SubscribeEvent
    public static void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        String keys = System.getProperty("tsr.wikiEntities");
        Minecraft mc = Minecraft.getInstance();
        if (entitiesDone || keys == null || keys.isBlank() || mc.level == null || mc.player == null || mc.screen != null && !(mc.screen instanceof PauseScreen)) return;
        if (++frames < 120) return;
        entitiesDone = true;
        Path dir = Path.of(System.getProperty("tsr.wikiIconDir", "D:/AI临时文件/icons_render"));
        int ok = 0;
        int fail = 0;
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            ThermalShockReforged.LOGGER.error("Wiki entity export cannot create directory {}", dir, e);
            return;
        }
        for (String key : keys.split(",")) {
            String path = key.trim();
            if (path.isEmpty()) continue;
            var type = Registry.ENTITY_TYPE.getOptional(new ResourceLocation(ThermalShockReforged.MOD_ID, path));
            Entity entity = null;
            try {
                if (type.isPresent()) entity = type.get().create(mc.level);
            } catch (Throwable t) {
                ThermalShockReforged.LOGGER.error("Wiki entity export cannot create {}", path, t);
            }
            if (entity == null) {
                ThermalShockReforged.LOGGER.warn("Wiki entity export skipped unknown entity {}", path);
                fail++;
                continue;
            }
            try {
                entity.moveTo(mc.player.getX(), mc.player.getY(), mc.player.getZ(), 0, 0);
                renderEntity(mc, entity, property("tsr.wikiEntityScale", path, 1F), property("tsr.wikiEntityYaw", path, 35F), property("tsr.wikiEntityPitch", path, 12F), dir.resolve(path + "_raw.png"));
                ok++;
            } catch (Throwable t) {
                fail++;
                ThermalShockReforged.LOGGER.error("Wiki entity export failed for {}", path, t);
            }
        }
        ThermalShockReforged.LOGGER.info("Wiki entity export finished: {} images written, {} failures, directory {}", ok, fail, dir);
        if (Boolean.parseBoolean(System.getProperty("tsr.wikiIconsQuit", "true"))) mc.stop();
    }

    private static float property(String name, String key, float fallback) {
        float value = fallback;
        for (String entry : System.getProperty(name, "").split(",")) {
            String[] pair = entry.split(":");
            if (pair.length == 2 && pair[0].trim().equals("*")) value = Float.parseFloat(pair[1].trim());
        }
        for (String entry : System.getProperty(name, "").split(",")) {
            String[] pair = entry.split(":");
            if (pair.length == 2 && pair[0].trim().equals(key)) value = Float.parseFloat(pair[1].trim());
        }
        return value;
    }

    private static void renderEntity(Minecraft mc, Entity entity, float scaleMul, float yaw, float pitch, Path out) throws Exception {
        int size = 1024;
        TextureTarget target = new TextureTarget(size, size, true, Minecraft.ON_OSX);
        target.setClearColor(0, 0, 0, 0);
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(Matrix4f.orthographic(0, size, size, 0, 1000, 21000));
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        modelView.setIdentity();
        modelView.translate(0, 0, -11000);
        RenderSystem.applyModelViewMatrix();
        entity.setYRot(180F + yaw);
        entity.setYHeadRot(180F + yaw);
        entity.setYBodyRot(180F + yaw);
        entity.yRotO = entity.getYRot();
        entity.setXRot(0);
        entity.xRotO = 0;
        entity.setCustomName(null);
        entity.setCustomNameVisible(false);
        if (entity instanceof LivingEntity living) {
            living.yBodyRotO = living.yBodyRot;
            living.yHeadRotO = living.yHeadRot;
        }
        float extent = Math.max(entity.getBbHeight(), entity.getBbWidth());
        float scale = size * 0.3F * scaleMul / Math.max(extent, 0.1F);
        var camera = Vector3f.XP.rotationDegrees(pitch);
        var pose = Vector3f.ZP.rotationDegrees(180);
        pose.mul(camera);
        var graphics = new PoseStack();
        graphics.pushPose();
        graphics.translate(size / 2F, size / 2F, 0);
        graphics.scale(scale, scale, -scale);
        graphics.translate(0, entity.getBbHeight() / 2F, 0);
        graphics.mulPose(pose);
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        camera.conj(); camera.mul(Vector3f.YP.rotationDegrees(180)); dispatcher.overrideCameraOrientation(camera);
        dispatcher.setRenderShadow(false);
        RenderSystem.runAsFancy(() -> dispatcher.render(entity, 0, 0, 0, 0, 1F, graphics, mc.renderBuffers().bufferSource(), 15728880));
        mc.renderBuffers().bufferSource().endBatch();
        dispatcher.setRenderShadow(true);
        graphics.popPose();
        Lighting.setupFor3DItems();
        modelView.popPose();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
        NativeImage image = new NativeImage(size, size, false);
        RenderSystem.bindTexture(target.getColorTextureId());
        image.downloadTexture(0, false);
        image.flipY();
        image.writeToFile(out);
        image.close();
        target.destroyBuffers();
        mc.getMainRenderTarget().bindWrite(true);
    }

    private static void render(Minecraft mc, ItemStack stack, float rotY, Path out) throws Exception {
        int size = 1280;
        TextureTarget target = new TextureTarget(size, size, true, Minecraft.ON_OSX);
        target.setClearColor(0, 0, 0, 0);
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(Matrix4f.orthographic(-32, 48, 48, -32, 1000, 21000));
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        modelView.setIdentity();
        modelView.translate(0, 0, -11000);
        RenderSystem.applyModelViewMatrix();
        Lighting.setupFor3DItems();
        var graphics = new PoseStack();
        graphics.pushPose();
        graphics.translate(8, 8, 150);
        graphics.mulPose(Vector3f.YP.rotationDegrees(rotY));
        graphics.translate(-8, -8, -150);
        modelView.pushPose();
        modelView.mulPoseMatrix(graphics.last().pose());
        RenderSystem.applyModelViewMatrix();
        mc.getItemRenderer().renderAndDecorateItem(stack, 0, 0);
        modelView.popPose();
        RenderSystem.applyModelViewMatrix();
        graphics.popPose();
        mc.renderBuffers().bufferSource().endBatch();
        modelView.popPose();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
        NativeImage image = new NativeImage(size, size, false);
        RenderSystem.bindTexture(target.getColorTextureId());
        image.downloadTexture(0, false);
        image.flipY();
        image.writeToFile(out);
        image.close();
        target.destroyBuffers();
        mc.getMainRenderTarget().bindWrite(true);
    }
}

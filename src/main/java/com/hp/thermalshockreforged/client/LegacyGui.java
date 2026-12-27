package com.hp.thermalshockreforged.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public final class LegacyGui {
    public static void blit(PoseStack pose, ResourceLocation texture, int x, int y, float u, float v, int width, int height, int tw, int th) {
        RenderSystem.setShaderTexture(0, texture);
        GuiComponent.blit(pose, x, y, u, v, width, height, tw, th);
    }

    public static void blit(PoseStack pose, ResourceLocation texture, int x, int y, int width, int height,
                            float u, float v, int sourceWidth, int sourceHeight, int tw, int th) {
        RenderSystem.setShaderTexture(0, texture);
        GuiComponent.blit(pose, x, y, width, height, u, v, sourceWidth, sourceHeight, tw, th);
    }

    public static void drawString(PoseStack pose, Font font, Component value, int x, int y, int color, boolean shadow) {
        if (shadow) font.drawShadow(pose, value, x, y, color);
        else font.draw(pose, value, x, y, color);
    }

    public static void drawString(PoseStack pose, Font font, String value, int x, int y, int color, boolean shadow) {
        if (shadow) font.drawShadow(pose, value, x, y, color);
        else font.draw(pose, value, x, y, color);
    }

    public static void drawString(PoseStack pose, Font font, FormattedCharSequence value, int x, int y, int color, boolean shadow) {
        if (shadow) font.drawShadow(pose, value, x, y, color);
        else font.draw(pose, value, x, y, color);
    }

    private static void render(PoseStack pose, Runnable draw) {
        var stack = RenderSystem.getModelViewStack();
        stack.pushPose();
        stack.mulPoseMatrix(pose.last().pose());
        RenderSystem.applyModelViewMatrix();
        try { draw.run(); }
        finally {
            stack.popPose();
            RenderSystem.applyModelViewMatrix();
        }
    }

    public static void renderItem(PoseStack pose, ItemStack item, int x, int y) {
        render(pose, () -> Minecraft.getInstance().getItemRenderer().renderAndDecorateItem(item, x, y));
    }
    public static void renderFakeItem(PoseStack pose, ItemStack item, int x, int y) {
        render(pose, () -> Minecraft.getInstance().getItemRenderer().renderAndDecorateFakeItem(item, x, y));
    }
    public static void renderItemDecorations(PoseStack pose, Font font, ItemStack item, int x, int y, String text) {
        render(pose, () -> Minecraft.getInstance().getItemRenderer().renderGuiItemDecorations(font, item, x, y, text));
    }
}

package com.hp.thermalshockreforged.client;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.winter.CallingCards.MoveMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class MoveScreen extends AbstractContainerScreen<MoveMenu> {
    private int frame;
    public MoveScreen(MoveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = menu.done ? 276 : 176;
        imageHeight = menu.done ? 182 : 166;
    }
    @Override protected void init() {
        super.init();
        if (menu.done) addRenderableWidget(new ImageButton(0, 237, 161, 38, 20, "nextbuttona", Component.translatable("gui.done")));
        else {
            addRenderableWidget(new ImageButton(0, 100, 120, 20, 20, "nobuttonb", Component.translatable("gui.no")));
            addRenderableWidget(new ImageButton(1, 55, 121, 20, 20, "yesbuttonb", Component.translatable("gui.yes")));
        }
    }
    @Override protected void containerTick() { frame = (frame + 1) % 12; }
    @Override protected void renderBg(PoseStack graphics, float tick, int x, int y) {
        if (!menu.done) return;
        LegacyGui.blit(graphics, id("mainspeechbox"), leftPos, topPos + 103, 0, 0, 276, 276, 276, 276);
        LegacyGui.blit(graphics, id("mainlabelbox"), leftPos + 62, topPos - 30, 0, 0, 134, 134, 134, 134);
        LegacyGui.blit(graphics, id("concem2portrait"), leftPos - 32, topPos - 20, 0, frame * 128, 128, 128, 128, 1536);
    }
    @Override protected void renderLabels(PoseStack graphics, int x, int y) {
        if (!menu.done) {
            net.minecraft.client.gui.GuiComponent.drawCenteredString(graphics, font, title, 88, 0, -52429);
            for (int i = 1; i <= 5; i++) net.minecraft.client.gui.GuiComponent.drawCenteredString(graphics, font,
                    Component.translatable("gui.thermal_shock_reforged.calling_card_warn.label_line_" + i), 88, i == 5 ? 93 : 19 + 10 * i, -1);
            return;
        }
        LegacyGui.drawString(graphics, font, title, 67, 93, -1, false);
        int line = 112;
        for (String key : java.util.List.of("kutty", "especially_if_you_have_xp", "touch_ups_topside_im_sur", "but_im_sure_you_dont_mind")) {
            LegacyGui.drawString(graphics, font, Component.translatable("gui.thermal_shock_reforged.concierge_card_move.label_" + key), 9, line, -1, false);
            line += 11;
        }
    }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/screens/" + path + ".png"); }
    private final class ImageButton extends AbstractButton {
        private final int action;
        private final ResourceLocation texture;
        ImageButton(int action, int x, int y, int width, int height, String texture, Component label) { super(leftPos + x, topPos + y, width, height, label); this.action = action; this.texture = id("atlas/imagebutton_" + texture); }
        @Override public void onPress() { if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action); }
        @Override public void renderButton(PoseStack graphics, int mouseX, int mouseY, float partialTick) { RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); LegacyGui.blit(graphics, texture, x, y, 0, isHoveredOrFocused() ? height : 0, width, height, width, height * 2); com.hp.thermalshockreforged.client.ButtonLabels.draw(graphics, texture, x, y, width, height, isHoveredOrFocused()); RenderSystem.disableBlend(); }
        @Override public void updateNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
    }
}

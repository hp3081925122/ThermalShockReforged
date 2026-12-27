package com.hp.thermalshockreforged.client.npc.larvae;
import com.hp.thermalshockreforged.client.LegacyGui;

import com.hp.thermalshockreforged.client.dialogue.DialogueText;
import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.npc.larvae.*;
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

public final class LarvaeScreen extends AbstractContainerScreen<LarvaeMenu> {
    private static final ResourceLocation SPEECH = id("textures/screens/mainspeechbox.png");
    private static final ResourceLocation LABEL = id("textures/screens/mainlabelbox.png");
    private static final ResourceLocation UNETTE = id("textures/screens/unetteemote1portrait.png");
    private static final ResourceLocation PORTRAIT = id("textures/screens/lautemote1portrait.png");
    private final Clock clock;
    public LarvaeScreen(LarvaeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title); imageWidth = 276; imageHeight = 182;
        clock = Minecraft.getInstance().screen instanceof LarvaeScreen previous && previous.menu.npcUuid.equals(menu.npcUuid) ? previous.clock : new Clock();
    }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    @Override protected void init() {
        super.init();
        if (menu.page != LarvaePage.CONFIRM && menu.page != LarvaePage.LAUT_PAIN) addRenderableWidget(new Button(0, 237, 162, 38, "nextbuttona", Component.translatable("gui.proceed")));
        if (menu.page == LarvaePage.CONFIRM) {
            addRenderableWidget(new Button(0, 107, 87, 20, "yesbuttonb", Component.translatable("gui.yes")));
            addRenderableWidget(new Button(1, 147, 87, 20, "nobuttonb", Component.translatable("gui.no")));
        }
    }
    @Override protected void containerTick() { if (menu.page != LarvaePage.CONFIRM) clock.frame = clock.frame > 12 ? 0 : clock.frame + 1; }
    @Override public void render(PoseStack graphics, int mouseX, int mouseY, float partialTick) { super.render(graphics, mouseX, mouseY, partialTick); renderTooltip(graphics, mouseX, mouseY); }
    @Override protected void renderBg(PoseStack graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1, 1, 1, 1); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        LegacyGui.blit(graphics, SPEECH, leftPos, topPos + (menu.page == LarvaePage.CONFIRM ? 50 : 104), 0, 0, 276, 276, 276, 276);
        boolean unette = menu.page == LarvaePage.UHHH;
        boolean portrait = unette || menu.page == LarvaePage.LAUT_PAIN;
        if (menu.page != LarvaePage.CONFIRM) LegacyGui.blit(graphics, LABEL, leftPos + (portrait ? 62 : 0), topPos - 29, 0, 0, 134, 134, 134, 134);
        if (portrait) LegacyGui.blit(graphics, unette ? UNETTE : PORTRAIT, leftPos - 32, topPos - (unette ? 17 : 23), 0,
                Mth.clamp(clock.frame * 128, 0, 1408), 128, 128, 128, 1536);
        RenderSystem.disableBlend();
    }
    @Override protected void renderLabels(PoseStack graphics, int mouseX, int mouseY) { for (var line : menu.page.lines) DialogueText.draw(graphics, font, Component.translatable(menu.page.key(line)), line.x(), line.y(), line.color(), imageWidth, 11); }
    private static final class Clock { int frame; }
    private final class Button extends AbstractButton {
        private final int action;
        private final ResourceLocation texture;
        Button(int action, int x, int y, int width, String name, Component label) { super(leftPos + x, topPos + y, width, 20, label); this.action = action; texture = id("textures/screens/atlas/imagebutton_" + name + ".png"); }
        @Override public void onPress() { if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action); }
        @Override public void renderButton(PoseStack graphics, int mouseX, int mouseY, float partialTick) { RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); LegacyGui.blit(graphics, texture, x, y, 0, isHoveredOrFocused() ? 20 : 0, width, 20, width, 40); com.hp.thermalshockreforged.client.ButtonLabels.draw(graphics, texture, x, y, width, 20, isHoveredOrFocused()); RenderSystem.disableBlend(); }
        @Override public void updateNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
    }
}

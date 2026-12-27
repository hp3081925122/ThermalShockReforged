package com.hp.thermalshockreforged.client.npc.benzor;
import com.hp.thermalshockreforged.client.LegacyGui;

import com.hp.thermalshockreforged.client.dialogue.DialogueText;
import com.hp.thermalshockreforged.content.npc.benzor.*;
import com.hp.thermalshockreforged.entity.benzor.BenzorContent;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class BenzorScreen extends AbstractContainerScreen<BenzorMenu> {
    public BenzorScreen(BenzorMenu menu, Inventory inventory, Component title) { super(menu, inventory, title); imageWidth = menu.page.width; imageHeight = menu.page.height; }
    public static void register(com.hp.thermalshockreforged.client.ClientBindings event) { for (var page : BenzorPage.values()) event.register(BenzorMenus.menu(page), BenzorScreen::new); }
    private static ResourceLocation texture(String name) { return BenzorContent.id("textures/screens/" + name + ".png"); }
    @Override protected void init() { super.init(); for (var button : menu.page.buttons) addRenderableWidget(new ImageButton(button)); }
    @Override public void render(PoseStack graphics, int mouseX, int mouseY, float partialTick) { for (var child : children()) if (child instanceof ImageButton button) button.visible = menu.page != BenzorPage.INFO || button.action != 4 || menu.blackpowderAllowed(); super.render(graphics, mouseX, mouseY, partialTick); renderTooltip(graphics, mouseX, mouseY); if (menu.getCarried().isEmpty() && hoveredSlot == null) for (var image : menu.page.images) if (com.hp.thermalshockreforged.client.npc.NpcIcons.tooltip(graphics, font, image.texture(), leftPos + image.x(), topPos + image.y(), image.width(), image.height(), mouseX, mouseY)) break; }
    @Override protected void renderBg(PoseStack graphics, float partialTick, int mouseX, int mouseY) { RenderSystem.setShaderColor(1, 1, 1, 1); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); for (var image : menu.page.images) if (!com.hp.thermalshockreforged.client.npc.NpcIcons.draw(graphics, image.texture(), leftPos + image.x(), topPos + image.y(), image.width(), image.height())) LegacyGui.blit(graphics, texture(image.texture()), leftPos + image.x(), topPos + image.y(), 0, 0, image.width(), image.height(), image.textureWidth(), image.textureHeight()); RenderSystem.disableBlend(); }
    @Override protected void renderLabels(PoseStack graphics, int mouseX, int mouseY) { if (menu.page == BenzorPage.MAIN) DialogueText.draw(graphics, font, Component.translatable("gui.thermal_shock_reforged.benzor.intro_" + (menu.intro == 1 ? "1" : menu.intro == 2 ? "2" : "fallback")), 9, 112, -1, imageWidth, 0); for (var line : menu.page.lines) DialogueText.draw(graphics, font, Component.translatable(line.key()), line.x(), line.y(), line.color(), imageWidth, line.spacing()); }
    private final class ImageButton extends AbstractButton {
        private final int action;
        private final ResourceLocation texture;
        ImageButton(BenzorPage.Button button) { super(leftPos + button.x(), topPos + button.y(), button.width(), button.height(), Component.translatable("gui.thermal_shock_reforged.benzor.button_" + button.texture())); action = button.action(); texture = texture("atlas/imagebutton_" + button.texture()); }
        @Override public void onPress() { if (visible && minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action); }
        @Override public void renderButton(PoseStack graphics, int mouseX, int mouseY, float partialTick) { RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); LegacyGui.blit(graphics, texture, x, y, 0, isHoveredOrFocused() ? height : 0, width, height, width, height * 2); com.hp.thermalshockreforged.client.ButtonLabels.draw(graphics, texture, x, y, width, height, isHoveredOrFocused()); RenderSystem.disableBlend(); }
        @Override public void updateNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
    }
}

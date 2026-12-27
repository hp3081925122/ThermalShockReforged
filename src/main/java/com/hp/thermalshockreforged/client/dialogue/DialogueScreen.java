package com.hp.thermalshockreforged.client.dialogue;
import com.hp.thermalshockreforged.client.LegacyGui;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.dialogue.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class DialogueScreen extends AbstractContainerScreen<DialogueMenu> {
    private static final ResourceLocation SPEECH = new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/screens/mainspeechbox.png");
    private static final ResourceLocation LABEL = new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/screens/mainlabelbox.png");
    public DialogueScreen(DialogueMenu menu, Inventory inventory, Component title) { super(menu, inventory, title); imageWidth = 276; imageHeight = 182; }
    public static void register(com.hp.thermalshockreforged.client.ClientBindings event) { for (var page : DialoguePage.values()) event.register(DialogueContent.type(page), DialogueScreen::new); }
    @Override public void render(PoseStack graphics, int mouseX, int mouseY, float partialTick) { super.render(graphics, mouseX, mouseY, partialTick); renderTooltip(graphics, mouseX, mouseY); }
    @Override protected void renderBg(PoseStack graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1, 1, 1, 1); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        LegacyGui.blit(graphics, SPEECH, leftPos, topPos + 103, 0, 0, 276, 276, 276, 276);
        LegacyGui.blit(graphics, LABEL, leftPos, topPos - 30, 0, 0, 134, 134, 134, 134);
        RenderSystem.disableBlend();
    }
    @Override protected void renderLabels(PoseStack graphics, int mouseX, int mouseY) { for (var line : menu.page.lines) DialogueText.draw(graphics, font, Component.translatable(line.key()), line.x(), line.y(), -1, imageWidth, line.spacing()); }
}

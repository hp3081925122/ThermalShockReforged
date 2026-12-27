package com.hp.thermalshockreforged.client.qo;
import com.hp.thermalshockreforged.client.LegacyGui;

import com.hp.thermalshockreforged.client.dialogue.DialogueText;
import com.hp.thermalshockreforged.entity.qo.*;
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

public final class QoScreen extends AbstractContainerScreen<QoMenu> implements com.hp.thermalshockreforged.client.labmachinist.LabDialogueClock.Owner {
    private final com.hp.thermalshockreforged.client.labmachinist.LabDialogueClock clock;
    private final String openingSound;
    private boolean soundPlayed;
    public QoScreen(QoMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title); imageWidth = menu.page.width; imageHeight = menu.page.height;
        clock = Minecraft.getInstance().screen instanceof com.hp.thermalshockreforged.client.labmachinist.LabDialogueClock.Owner previous && previous.dialogueKey().equals(dialogueKey()) ? previous.dialogueClock() : new com.hp.thermalshockreforged.client.labmachinist.LabDialogueClock();
        openingSound = menu.openingSound;
    }
    private static ResourceLocation texture(String name) { return QoContent.id("textures/screens/" + name + ".png"); }
    @Override protected void init() {
        super.init();
        if (!soundPlayed && menu.page != QoPage.STRATUS_2 && minecraft != null && minecraft.level != null) {
            minecraft.level.playLocalSound(menu.anchor.getX(), menu.anchor.getY(), menu.anchor.getZ(), net.minecraft.core.Registry.SOUND_EVENT.get(QoContent.id(openingSound)), net.minecraft.sounds.SoundSource.NEUTRAL, 1, 1, false); soundPlayed = true;
        }
        for (var button : menu.page.buttons) {
            addRenderableWidget(new ImageButton(button));
        }
    }
    @Override protected void containerTick() {
        if (menu.page != QoPage.STRATUS_2) clock.frame = clock.frame > 12 ? 0 : clock.frame + 1;
    }
    @Override public void render(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick); renderTooltip(graphics, mouseX, mouseY); if (menu.getCarried().isEmpty() && hoveredSlot == null) for (var image : menu.page.images) if (com.hp.thermalshockreforged.client.npc.NpcIcons.tooltip(graphics, font, image.texture(), leftPos + image.x(), topPos + image.y(), image.width(), image.height(), mouseX, mouseY)) break;
    }
    @Override protected void renderBg(PoseStack graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1, 1, 1, 1); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        for (var image : menu.page.images) if (!com.hp.thermalshockreforged.client.npc.NpcIcons.draw(graphics, image.texture(), leftPos + image.x(), topPos + image.y(), image.width(), image.height())) LegacyGui.blit(graphics, texture(image.texture()), leftPos + image.x(), topPos + image.y(), 0, image.animated() ? Mth.clamp(clock.frame * 128, 0, 1408) : 0, image.width(), image.height(), image.textureWidth(), image.textureHeight());
        RenderSystem.disableBlend();
    }
    @Override protected void renderLabels(PoseStack graphics, int mouseX, int mouseY) {
        for (var line : menu.page.lines) DialogueText.draw(graphics, font, Component.translatable(line.key()), line.x(), line.y(), line.color(), imageWidth, line.spacing());
    }
    @Override public com.hp.thermalshockreforged.client.labmachinist.LabDialogueClock dialogueClock() { return clock; }
    @Override public String dialogueKey() { return menu.npcUuid.toString(); }
    private final class ImageButton extends AbstractButton {
        private final int action;
        private final ResourceLocation texture;
        ImageButton(QoPage.Button button) {
            super(leftPos + button.x(), topPos + button.y(), button.width(), button.height(), Component.translatable("gui.thermal_shock_reforged.qo.button_" + button.texture()));
            action = button.action(); texture = texture("atlas/imagebutton_" + button.texture());
        }
        @Override public void onPress() { if (action >= 0 && minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action); }
        @Override public void renderButton(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
            RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); LegacyGui.blit(graphics, texture, x, y, 0, isHoveredOrFocused() ? height : 0, width, height, width, height * 2); com.hp.thermalshockreforged.client.ButtonLabels.draw(graphics, texture, x, y, width, height, isHoveredOrFocused()); RenderSystem.disableBlend();
        }
        @Override public void updateNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
    }
}

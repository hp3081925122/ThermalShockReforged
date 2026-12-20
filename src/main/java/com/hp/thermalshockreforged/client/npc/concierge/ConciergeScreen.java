package com.hp.thermalshockreforged.client.npc.concierge;

import com.hp.thermalshockreforged.client.dialogue.DialogueText;
import com.hp.thermalshockreforged.content.npc.concierge.*;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class ConciergeScreen extends AbstractContainerScreen<ConciergeMenu> {
    private final Clock clock;
    private ImageButton vilebath, bonus;
    private int previousTrades;
    private int spiceSoundTicks, levelSoundTicks;
    public ConciergeScreen(ConciergeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title); imageWidth = menu.page.width; imageHeight = menu.page.height;
        clock = Minecraft.getInstance().screen instanceof ConciergeScreen previous && previous.menu.npcUuid.equals(menu.npcUuid) ? previous.clock : new Clock();
        var level = Minecraft.getInstance().level;
        var sound = BuiltInRegistries.SOUND_EVENT.get(ConciergeContent.id("thermalshockjingle"));
        if (menu.page == ConciergePage.FINISH && level != null && sound != null) level.playLocalSound(menu.anchor.getX(), menu.anchor.getY(), menu.anchor.getZ(), sound, SoundSource.NEUTRAL, 1, 1, false);
    }
    private static ResourceLocation texture(String name) { return ConciergeContent.id("textures/screens/" + name + ".png"); }
    @Override protected void init() {
        super.init();
        for (var button : menu.page.buttons) {
            var widget = addRenderableWidget(new ImageButton(button));
            if (menu.page == ConciergePage.MAIN && button.action() == 3) { bonus = widget; widget.visible = menu.bonusAllowed(); }
            if (menu.page == ConciergePage.INFO && button.action() == 3) { vilebath = widget; widget.visible = menu.vilebathAllowed(); }
        }
    }
    @Override protected void containerTick() {
        if (menu.page.trade == null) clock.frame = clock.frame > 12 ? 0 : clock.frame + 1;
        if (bonus != null) bonus.visible = menu.bonusAllowed();
        if (menu.page.trade != null && menu.transactionCount() != previousTrades) {
            previousTrades = menu.transactionCount();
            purchaseSound(ConciergeContent.id("npcbuy"), 1, 1);
            var recipe = com.hp.thermalshockreforged.content.recipe.NpcTradeRecipe.get(minecraft.level, menu.page.trade);
            if (recipe != null && (menu.page.bonus() || menu.page == ConciergePage.BIOFUSER || menu.page == ConciergePage.BIOSAMPLER)) {
                int spice = recipe.cost(BuiltInRegistries.ITEM.get(ConciergeContent.id("adamantine_spice")));
                spiceSoundTicks = spice > 1 ? Math.min(120, spice * 2) : 0;
                levelSoundTicks = Math.min(120, recipe.levels() * 2);
            }
        }
        if (spiceSoundTicks > 0 && spiceSoundTicks-- % 2 == 0) purchaseSound(ResourceLocation.withDefaultNamespace("block.dispenser.fail"), .5F, 5);
        if (levelSoundTicks > 0 && levelSoundTicks-- % 2 == 0) purchaseSound(ResourceLocation.withDefaultNamespace("entity.experience_orb.pickup"), .5F, 5);
    }
    private void purchaseSound(ResourceLocation id, float volume, float pitch) {
        var level = Minecraft.getInstance().level;
        if (level != null) level.playLocalSound(menu.anchor.getX(), menu.anchor.getY(), menu.anchor.getZ(), BuiltInRegistries.SOUND_EVENT.get(id), SoundSource.NEUTRAL, volume, pitch, false);
        if (vilebath != null) vilebath.visible = menu.vilebathAllowed();
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick); renderTooltip(graphics, mouseX, mouseY); if (menu.getCarried().isEmpty() && hoveredSlot == null) for (var image : menu.page.images) if (com.hp.thermalshockreforged.client.npc.NpcIcons.tooltip(graphics, font, image.texture(), leftPos + image.x(), topPos + image.y(), image.width(), image.height(), mouseX, mouseY)) break; if (menu.getCarried().isEmpty()) for (var line : menu.page.lines) if (com.hp.thermalshockreforged.client.npc.NpcTradeLabels.tooltip(graphics, font, line.key(), leftPos + line.x(), topPos + line.y(), mouseX, mouseY)) break;
        if (menu.page == ConciergePage.ERRAND_3 && mouseX >= leftPos + 229 && mouseX <= leftPos + 253 && mouseY >= topPos + 25 && mouseY <= topPos + 49) graphics.renderTooltip(font, Component.translatable("gui.thermal_shock_reforged.conc_errand_1_epl_3.tooltip_primordial_blood"), mouseX, mouseY);
    }
    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1, 1, 1, 1); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        for (var image : menu.page.images) if (!com.hp.thermalshockreforged.client.npc.NpcIcons.draw(graphics, image.texture(), leftPos + image.x(), topPos + image.y(), image.width(), image.height())) graphics.blit(texture(image.texture()), leftPos + image.x(), topPos + image.y(), 0, image.animated() ? Mth.clamp(clock.frame * 128, 0, 1408) : 0, image.width(), image.height(), image.textureWidth(), image.textureHeight());
        RenderSystem.disableBlend();
    }
    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        if (menu.page == ConciergePage.MAIN) DialogueText.draw(graphics, font, Component.translatable("gui.thermal_shock_reforged.concierge.intro_" + (menu.intro == 1 ? "1" : menu.intro == 2 ? "2" : "fallback")), 9, 112, -1, imageWidth, 0);
        for (var line : menu.page.lines) DialogueText.draw(graphics, font, com.hp.thermalshockreforged.client.npc.NpcTradeLabels.text(line.key()), line.x(), line.y(), line.color(), imageWidth, line.spacing());
    }
    private static final class Clock { int frame; }
    private final class ImageButton extends AbstractButton {
        private final int action;
        private final ResourceLocation texture;
        ImageButton(ConciergePage.Button button) {
            super(leftPos + button.x(), topPos + button.y(), button.width(), button.height(), Component.translatable("gui.thermal_shock_reforged.concierge.button_" + button.texture()));
            action = button.action(); texture = texture("atlas/imagebutton_" + button.texture());
        }
        @Override public void onPress() { if (action >= 0 && minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action); }
        @Override protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); graphics.blit(texture, getX(), getY(), 0, isHoveredOrFocused() ? height : 0, width, height, width, height * 2); com.hp.thermalshockreforged.client.ButtonLabels.draw(graphics, texture, getX(), getY(), width, height, isHoveredOrFocused()); RenderSystem.disableBlend();
        }
        @Override protected void updateWidgetNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
    }
}

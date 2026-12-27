package com.hp.thermalshockreforged.client.npc.portrait;
import com.hp.thermalshockreforged.client.LegacyGui;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.client.dialogue.DialogueText;
import com.hp.thermalshockreforged.content.npc.portrait.PortraitMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class PortraitScreen extends AbstractContainerScreen<PortraitMenu> {
    public PortraitScreen(PortraitMenu menu, Inventory inventory, Component title) { super(menu, inventory, title); imageWidth = 276; imageHeight = 182; }
    @Override public void render(PoseStack graphics, int mouseX, int mouseY, float partialTick) { super.render(graphics, mouseX, mouseY, partialTick); renderTooltip(graphics, mouseX, mouseY); }
    @Override protected void renderBg(PoseStack graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1, 1, 1, 1); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        LegacyGui.blit(graphics, new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/screens/mainspeechbox.png"), leftPos, topPos + 103, 0, 0, 276, 276, 276, 276);
        LegacyGui.blit(graphics, new ResourceLocation(ThermalShockReforged.MOD_ID, "textures/screens/mainlabelbox.png"), leftPos, topPos - 30, 0, 0, 134, 134, 134, 134);
        RenderSystem.disableBlend();
    }
    private Component text(String key) { return Component.translatable("gui." + ThermalShockReforged.MOD_ID + ".laven_civil_" + menu.page + "_tlk.label_" + key); }
    private Component dialogue() {
        var result = Component.empty().append(text("kutty")).append(Component.literal("\n"));
        result.append(text(switch (menu.page) {
            case 2 -> "shocked_dialogue";
            case 3 -> "our_snow_is_really_dusty_for_s";
            case 4 -> "between_the_stars";
            default -> "supporter_dialogue";
        }));
        if (menu.page == 3) result.append(Component.literal(" ")).append(text("shocked"));
        if (menu.page == 1) result.append(Component.literal("\n")).append(text("spot_dialogue"));
        return result;
    }
    @Override protected void renderLabels(PoseStack graphics, int mouseX, int mouseY) {
        LegacyGui.drawString(graphics, font, text("concierge"), 5, 93, -1, false);
        DialogueText.draw(graphics, font, dialogue(), 9, 112, -1, imageWidth, 0);
    }
}

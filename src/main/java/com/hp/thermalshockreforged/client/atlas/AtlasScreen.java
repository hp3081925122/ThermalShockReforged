package com.hp.thermalshockreforged.client.atlas;
import com.hp.thermalshockreforged.client.LegacyGui;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.atlas.AtlasMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class AtlasScreen extends AbstractContainerScreen<AtlasMenu> {
    private static java.lang.ref.WeakReference<net.minecraft.client.multiplayer.ClientLevel> palaceSky = new java.lang.ref.WeakReference<>(null);
    private static long requestedAt;
    private static java.lang.ref.WeakReference<net.minecraft.client.multiplayer.ClientPacketListener> departure = new java.lang.ref.WeakReference<>(null);

    // 星图进入宫殿使用独立月相，维度传送与重新登录遵循维度默认月相。
    public static boolean palaceSky(net.minecraft.client.multiplayer.ClientLevel level) {
        if (palaceSky.get() == level) return true;
        var origin = departure.get();
        if (origin == null || origin != Minecraft.getInstance().getConnection() || System.nanoTime() - requestedAt > 30_000_000_000L) return false;
        departure.clear();
        if (!level.dimension().equals(com.hp.thermalshockreforged.content.atlas.AtlasContent.PALACE)) return false;
        palaceSky = new java.lang.ref.WeakReference<>(level);
        return true;
    }
    private static final ResourceLocation BACKGROUND = id("textures/screens/atlas_rubicon.png");
    public AtlasScreen(AtlasMenu menu, Inventory inventory, Component title) { super(menu, inventory, title); imageWidth = 196; imageHeight = 196; }
    private static ResourceLocation id(String path) { return new ResourceLocation(ThermalShockReforged.MOD_ID, path); }
    @Override protected void init() {
        super.init();
        addRenderableWidget(new AtlasButton(0, 43, 83, "atlas_button_inac", Component.translatable("gui.thermal_shock_reforged.atlas_menu.button_loqendia")));
        addRenderableWidget(new AtlasButton(1, 114, 130, "atlas_button_inac1", Component.translatable("generator.minecraft.normal")));
        addRenderableWidget(new AtlasButton(2, 124, 53, "atlas_button_inac2", Component.translatable("gui.thermal_shock_reforged.atlas_menu.button_palace")));
    }
    @Override public void render(PoseStack graphics, int mouseX, int mouseY, float partialTick) { super.render(graphics, mouseX, mouseY, partialTick); renderTooltip(graphics, mouseX, mouseY); }
    @Override protected void renderBg(PoseStack graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1, 1, 1, 1); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        LegacyGui.blit(graphics, BACKGROUND, leftPos + 2, topPos + 2, 0, 0, 192, 192, 192, 192);
        RenderSystem.disableBlend();
    }
    @Override protected void renderLabels(PoseStack graphics, int mouseX, int mouseY) { LegacyGui.drawString(graphics, font, Component.translatable("gui.thermal_shock_reforged.atlas_menu.label_fabricator_guide"), 2, -9, -1, false); }
    private final class AtlasButton extends AbstractButton {
        private final int destination;
        private final ResourceLocation texture;
        AtlasButton(int destination, int x, int y, String texture, Component label) { super(leftPos + x, topPos + y, 20, 20, label); this.destination = destination; this.texture = id("textures/screens/atlas/imagebutton_" + texture + ".png"); }
        @Override public void onPress() {
            if (minecraft == null || minecraft.gameMode == null) return;
            departure.clear();
            if (destination == 2 && minecraft.level != null && !minecraft.level.dimension().equals(com.hp.thermalshockreforged.content.atlas.AtlasContent.PALACE)) {
                requestedAt = System.nanoTime();
                departure = new java.lang.ref.WeakReference<>(minecraft.getConnection());
            }
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, destination);
        }
        @Override public void renderButton(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
            RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
            LegacyGui.blit(graphics, texture, x, y, 0, isHoveredOrFocused() ? 20 : 0, 20, 20, 20, 40);
            RenderSystem.disableBlend();
        }
        @Override public void updateNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
    }
}

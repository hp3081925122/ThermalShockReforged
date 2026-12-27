package com.hp.thermalshockreforged.content.npc.sopel;

import com.hp.thermalshockreforged.content.decor.geo.*;
import com.hp.thermalshockreforged.entity.sopel.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class SopelMenu extends AbstractContainerMenu {
    public final SopelPage page;
    public final BlockPos anchor;
    private final Player owner;
    private final Level level;
    private final HighDirectorSopelEntity body;
    private boolean changedPage;

    public SopelMenu(SopelPage page, int id, Inventory inventory, BlockPos pos, HighDirectorSopelEntity body) {
        super(SopelContent.menu(page), id);
        this.page = page;
        anchor = pos.immutable();
        owner = inventory.player;
        level = owner.getLevel();
        this.body = body;
    }
    @Override public boolean stillValid(Player player) {
        if (player != owner || player.getLevel() != level || !player.isAlive() || !level.hasChunkAt(anchor)) return false;
        if (page == SopelPage.END) return level.isClientSide || body != null && body.isAlive() && body.getLevel() == level
                && body.getType() == SopelEntityContent.DOWNED.get() && player.distanceToSqr(body) <= 64;
        return AbstractContainerMenu.stillValid(ContainerLevelAccess.create(level, anchor), player, GeoDecorContent.block(GeoDecorKind.DESK_DIRECTOR));
    }
    @Override public boolean clickMenuButton(Player player, int button) {
        if (changedPage || !(player instanceof ServerPlayer server) || player.containerMenu != this || !stillValid(player)
                || button < 0 || button > (page == SopelPage.CHOICE ? 1 : 0)) return false;
        var next = page.next(button);
        if (page == SopelPage.INTRO_1 && !SopelContent.has(player, "virustone")) {
            next = SopelContent.has(player, "keystone") ? SopelPage.SECRET : SopelPage.ALT_1;
        }
        changedPage = true;
        if (next != null) {
            if (SopelContent.open(server, anchor, next)) return true;
            changedPage = false;
            return false;
        }
        server.closeContainer();
        if (page == SopelPage.END) SopelProgress.complete(body);
        else if (page != SopelPage.ALT_3) DeskDirectorBlock.begin(server, anchor);
        return true;
    }
    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}

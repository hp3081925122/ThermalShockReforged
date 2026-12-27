package com.hp.thermalshockreforged.content.npc.portrait;

import java.util.UUID;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class PortraitMenu extends AbstractContainerMenu {
    public final int page;
    private final int npcId;
    private final UUID npcUuid;
    private final Player owner;
    private final Level level;
    public PortraitMenu(int page, int id, Inventory inventory, int npcId, UUID npcUuid) { super(PortraitContent.menu(page), id); this.page = page; this.npcId = npcId; this.npcUuid = npcUuid; owner = inventory.player; level = owner.getLevel(); }
    @Override public boolean stillValid(Player player) {
        return player == owner && player.getLevel() == level && player.isAlive()
                && level.getEntity(npcId) instanceof PortraitCharacterEntity npc && npc.getUUID().equals(npcUuid)
                && npc.isAlive() && !npc.isRemoved() && player.distanceToSqr(npc) <= 64
                && npc.texture().equals(switch (page) { case 2 -> "portrait_ibex"; case 3 -> "portrait_abyssi"; case 4 -> "portrait_xiao"; default -> "portrait_default"; });
    }
    @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
}

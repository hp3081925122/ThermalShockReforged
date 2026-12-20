package com.hp.thermalshockreforged.content.npc.larvae;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.recipe.NpcTradeRecipe;
import com.hp.thermalshockreforged.entity.qo.QoMenu;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class LarvaeMenu extends AbstractContainerMenu {
    public final LarvaePage page;
    public final UUID npcUuid;
    private final int npcId;
    private final BlockPos anchor;
    private final Player owner;
    private final Level level;
    private boolean committed;
    public LarvaeMenu(LarvaePage page, int id, Inventory inventory, int npcId, UUID npcUuid, BlockPos anchor) {
        super(LarvaeContent.menu(page), id); this.page = page; this.npcId = npcId; this.npcUuid = npcUuid; this.anchor = anchor.immutable(); owner = inventory.player; level = owner.level();
    }
    private LarvaeEntity npc() { return level.getEntity(npcId) instanceof LarvaeEntity npc && npc.getUUID().equals(npcUuid) ? npc : null; }
    @Override public boolean stillValid(Player player) {
        var npc = npc();
        return player == owner && player.level() == level && player.isAlive() && npc != null && npc.isAlive() && !npc.isRemoved() && player.distanceToSqr(npc) <= 64 && npc.isLaut() == (page == LarvaePage.LAUT_PAIN);
    }

    @Override public boolean clickMenuButton(Player player, int button) {
        if (committed || !(player instanceof ServerPlayer server) || player.containerMenu != this || !stillValid(player)
                || page == LarvaePage.LAUT_PAIN || button != 0 && (page != LarvaePage.CONFIRM || button != 1)) return false;
        committed = true;
        LarvaePage next = switch (page) {
            case EPL_1 -> LarvaePage.EPL_2;
            case EPL_2 -> LarvaePage.EPL_3;
            case EPL_3 -> {
                award(server, "spooky_month_1");
                yield LarvaePage.EPL_4;
            }
            case EPL_4 -> candyCount(server) > 0 ? LarvaePage.CONFIRM : null;
            case CONFIRM -> button == 1 ? LarvaePage.EPL_6 : accept(server);
            default -> null;
        };
        if (next != null) LarvaeContent.open(server, npc(), anchor, next);
        else server.closeContainer();
        return true;
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ThermalShockReforged.MOD_ID, path);
    }

    private static void award(ServerPlayer player, String path) {
        var advancement = player.level().getServer().getAdvancements().get(id(path));
        if (advancement == null) return;
        var progress = player.getAdvancements().getOrStartProgress(advancement);
        if (!progress.isDone()) for (var criterion : progress.getRemainingCriteria()) player.getAdvancements().award(advancement, criterion);
    }

    private static int candyCount(ServerPlayer player) {
        var candy = BuiltInRegistries.ITEM.getValue(id("swirly_pop"));
        if (candy == Items.AIR) return 0;
        var inventory = player.getInventory();
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (slot >= Inventory.INVENTORY_SIZE && slot != Inventory.SLOT_OFFHAND) continue;
            var stack = inventory.getItem(slot);
            if (stack.is(candy)) count += stack.getCount();
        }
        return count;
    }

    private LarvaePage accept(ServerPlayer player) {
        if (QoMenu.completed(player, "spooky_month_2")) return LarvaePage.EPL_10;
        var button = BuiltInRegistries.ITEM.getValue(id("loose_button"));
        if (!QoMenu.completed(player, "spooky_month_1") || player.level().getServer().getAdvancements().get(id("spooky_month_2")) == null || button == Items.AIR) return null;
        int count = candyCount(player);
        // 隐藏对白保留原作满背包分支，确认时重新核对实际数量，防止重复领奖。
        if (count == 0 || count > 3 && count < 36) return null;
        if (count <= 3 && !NpcTradeRecipe.pay(player, BuiltInRegistries.ITEM.getValue(id("swirly_pop")), count)) return null;
        award(player, "spooky_month_2");
        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(button));
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.Holder.direct(BuiltInRegistries.SOUND_EVENT.getValue(id("thermalshockjingle"))), SoundSource.NEUTRAL, player.getX(), player.getY(), player.getZ(), 1, 1, player.getRandom().nextLong()));
        if (count >= 36) {
            player.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.Holder.direct(BuiltInRegistries.SOUND_EVENT.getValue(id("unette_main_speak"))), SoundSource.VOICE, player.getX(), player.getY(), player.getZ(), 1, 1, player.getRandom().nextLong()));
            return LarvaePage.UHHH;
        }
        player.giveExperiencePoints(count * 100);
        ThermalShockReforged.LOGGER.debug("Larvae errand completed: player={}, npc={}, candy={}", player.getUUID(), npcUuid, count);
        return switch (count) {
            case 1 -> LarvaePage.EPL_7;
            case 2 -> LarvaePage.EPL_8;
            default -> LarvaePage.EPL_9;
        };
    }

    @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
}

package com.hp.thermalshockreforged.content.npc.concierge;

import com.hp.thermalshockreforged.content.recipe.NpcTradeRecipe;
import net.minecraft.server.level.ServerPlayer;

public final class ConciergeTrade {
    private ConciergeTrade() { }

    public static boolean buy(ServerPlayer player, String page) {
        var recipe = NpcTradeRecipe.get(player.level(), page);
        if (recipe == null) return false;
        boolean quest = recipe.requires().isPresent() && recipe.requires().get().equals(ConciergeContent.id("blasphemy_4")) && ConciergeQuest.completed(player);
        if (!quest && !recipe.allowed(player)) return false;
        // 尖塔木原木按原作要求至少持有两份香料，实际收取一份。
        if (page.equals("conc_trade_spirewood") && recipe.costs().size() == 1 && recipe.costs().getFirst().count() == 1) {
            var spice = recipe.costs().getFirst().item().value();
            int owned = 0;
            var inventory = player.getInventory();
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                var stack = inventory.getItem(slot);
                if (stack.is(spice)) owned += stack.getCount();
            }
            if (owned < 2) return false;
        }
        return recipe.trade(player);
    }
}

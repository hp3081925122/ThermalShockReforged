package com.hp.thermalshockreforged.backport;

import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraftforge.network.NetworkHooks;

public final class MenuOpener {
    public interface Dialogue extends MenuProvider { boolean shouldTriggerClientSideContainerClosingOnOpen(); }
    public static OptionalInt open(ServerPlayer player, MenuProvider provider, BlockPos pos) {
        return open(player, provider, buffer -> buffer.writeBlockPos(pos));
    }

    public static OptionalInt open(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> writer) {
        var previous = player.containerMenu;
        if (provider instanceof Dialogue dialogue && dialogue.shouldTriggerClientSideContainerClosingOnOpen() && previous != player.inventoryMenu) player.closeContainer();
        NetworkHooks.openScreen(player, provider, writer);
        return player.containerMenu == previous || player.containerMenu == player.inventoryMenu
                ? OptionalInt.empty() : OptionalInt.of(player.containerMenu.containerId);
    }
}

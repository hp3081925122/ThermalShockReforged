package com.hp.thermalshockreforged.content.npc.sopel;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.decor.geo.*;
import java.util.EnumMap;
import com.hp.thermalshockreforged.entity.sopel.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.*;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.*;

public final class SopelContent {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registry.MENU_REGISTRY, ThermalShockReforged.MOD_ID);
    private static final EnumMap<SopelPage, RegistryObject<MenuType<SopelMenu>>> TYPES = new EnumMap<>(SopelPage.class);
    static { for (var page : SopelPage.values()) TYPES.put(page, MENUS.register(page.id, () -> IForgeMenuType.create((id, inventory, data) -> new SopelMenu(page, id, inventory, data.readBlockPos(), null)))); }
    private SopelContent() { }
    public static MenuType<SopelMenu> menu(SopelPage page) { return TYPES.get(page).get(); }
    public static void register(IEventBus bus) { MENUS.register(bus); }
    static boolean has(Player player, String path) {
        return player.getInventory().contains(new ItemStack(Registry.ITEM.get(SopelEntityContent.id(path))));
    }
    public static boolean open(ServerPlayer player, BlockPos pos, SopelPage page) {
        var level = player.getLevel();
        if (!level.hasChunkAt(pos) || !level.getBlockState(pos).is(GeoDecorContent.block(GeoDecorKind.DESK_DIRECTOR))
                || player.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) > 64) return false;
        if (page == SopelPage.INTRO_1) {
            if (SopelProgress.defeated(level)) page = SopelPage.REFIGHT;
            else if (!has(player, "virustone") && has(player, "keystone")) page = SopelPage.SECRET;
        }
        return display(player, pos, page, null);
    }
    public static void end(ServerPlayer player, HighDirectorSopelEntity body) {
        display(player, body.blockPosition(), SopelPage.END, body);
    }
    private static boolean display(ServerPlayer player, BlockPos pos, SopelPage page, HighDirectorSopelEntity body) {
        BlockPos fixed = pos.immutable();
        var opened = com.hp.thermalshockreforged.backport.MenuOpener.open(player, new SimpleMenuProvider((id, inventory, owner) -> new SopelMenu(page, id, inventory, fixed, body), Component.translatable("entity.thermal_shock_reforged.high_director_sopel")), buffer -> buffer.writeBlockPos(fixed));
        if (opened.isPresent() && page != SopelPage.CHOICE) player.connection.send(new ClientboundSoundPacket(Registry.SOUND_EVENT.get(new ResourceLocation(ThermalShockReforged.MOD_ID, "sopel_main_speak")), SoundSource.VOICE, fixed.getX(), fixed.getY(), fixed.getZ(), 1, 1, player.getRandom().nextLong()));
        return opened.isPresent();
    }
}

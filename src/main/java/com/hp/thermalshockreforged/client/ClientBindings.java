package com.hp.thermalshockreforged.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class ClientBindings {
    public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> factory) {
        MenuScreens.register(type, factory);
    }

    public void registerBlock(net.minecraftforge.client.extensions.common.IClientBlockExtensions extensions, net.minecraft.world.level.block.Block... targets) {
        for (var target : targets) ((com.hp.thermalshockreforged.mixin.BlockExtensionAccess) target).thermalShockReforged$setExtensions(extensions);
    }

    public void registerItem(net.minecraftforge.client.extensions.common.IClientItemExtensions extensions, net.minecraft.world.item.Item... targets) {
        for (var target : targets) ((com.hp.thermalshockreforged.mixin.ItemExtensionAccess) target).thermalShockReforged$setExtensions(extensions);
    }

    public void registerFluidType(net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions extensions, net.minecraftforge.fluids.FluidType... targets) {
        for (var target : targets) ((com.hp.thermalshockreforged.mixin.FluidTypeExtensionAccess) target).thermalShockReforged$setExtensions(extensions);
    }

    public void registerMobEffect(net.minecraftforge.client.extensions.common.IClientMobEffectExtensions extensions, net.minecraft.world.effect.MobEffect... targets) {
        for (var target : targets) ((com.hp.thermalshockreforged.mixin.MobEffectExtensionAccess) target).thermalShockReforged$setExtensions(extensions);
    }
}

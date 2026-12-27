package com.hp.thermalshockreforged.gametest;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Registry;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.RegisterEvent;

@Mod.EventBusSubscriber(modid = ThermalShockReforged.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class Checks {
    static Item modular;

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registry.ITEM_REGISTRY, helper -> {
            modular = new Item(new Item.Properties()) {
                @Override public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
                    return state.is(BlockTags.MINEABLE_WITH_PICKAXE);
                }
                @Override public float getDestroySpeed(ItemStack stack, BlockState state) {
                    return state.is(BlockTags.MINEABLE_WITH_PICKAXE) ? 8 : 1;
                }
            };
            helper.register("migration_modular_tool", modular);
        });
    }

    public static void require(GameTestHelper helper, boolean passed, String message) {
        if (!passed) helper.fail(message);
    }
}

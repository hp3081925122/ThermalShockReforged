package com.hp.thermalshockreforged.content;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import com.hp.thermalshockreforged.content.InteractiveBlocks.BlockSetType;

public final class InteractiveBlocks {
    public enum BlockSetType { OAK, STONE, IRON }
    private InteractiveBlocks() {
    }

    public static Block door(BlockBehaviour.Properties properties, BlockSetType type, int light, int flammability, String... descriptions) {
        List<String> tooltip = List.of(descriptions);
        return new DoorBlock(properties.noOcclusion()) {
            @Override
            public int getLightBlock(BlockState state, BlockGetter level, BlockPos position) {
                return light < 0 ? super.getLightBlock(state, level, position) : light;
            }

            @Override
            public int getFlammability(BlockState state, BlockGetter level, BlockPos position, Direction face) {
                return flammability < 0 ? super.getFlammability(state, level, position, face) : flammability;
            }

            @Override
            public void appendHoverText(ItemStack stack, net.minecraft.world.level.BlockGetter context, List<Component> lines, TooltipFlag flag) {
                super.appendHoverText(stack, context, lines, flag);
                tooltip.forEach(key -> lines.add(Component.translatable(key)));
            }
        };
    }

    public static Block trapdoor(BlockBehaviour.Properties properties, BlockSetType type, int light, int flammability, String... descriptions) {
        List<String> tooltip = List.of(descriptions);
        return new TrapDoorBlock(properties.noOcclusion()) {
            @Override
            public int getLightBlock(BlockState state, BlockGetter level, BlockPos position) {
                return light < 0 ? super.getLightBlock(state, level, position) : light;
            }

            @Override
            public int getFlammability(BlockState state, BlockGetter level, BlockPos position, Direction face) {
                return flammability < 0 ? super.getFlammability(state, level, position, face) : flammability;
            }

            @Override
            public void appendHoverText(ItemStack stack, net.minecraft.world.level.BlockGetter context, List<Component> lines, TooltipFlag flag) {
                super.appendHoverText(stack, context, lines, flag);
                tooltip.forEach(key -> lines.add(Component.translatable(key)));
            }
        };
    }

    public static Block button(BlockBehaviour.Properties properties, BlockSetType type, int pressTicks, int light, int flammability, String... descriptions) {
        List<String> tooltip = List.of(descriptions);
        if (pressTicks != (type == BlockSetType.OAK ? 30 : 20)) throw new IllegalArgumentException("Unsupported button duration " + pressTicks);
        return new ButtonBlock(type == BlockSetType.OAK, properties) {
            @Override protected net.minecraft.sounds.SoundEvent getSound(boolean pressed) {
                if (type == BlockSetType.OAK) return pressed ? net.minecraft.sounds.SoundEvents.WOODEN_BUTTON_CLICK_ON : net.minecraft.sounds.SoundEvents.WOODEN_BUTTON_CLICK_OFF;
                return pressed ? net.minecraft.sounds.SoundEvents.STONE_BUTTON_CLICK_ON : net.minecraft.sounds.SoundEvents.STONE_BUTTON_CLICK_OFF;
            }

            @Override
            public int getLightBlock(BlockState state, BlockGetter level, BlockPos position) {
                return light < 0 ? super.getLightBlock(state, level, position) : light;
            }

            @Override
            public int getFlammability(BlockState state, BlockGetter level, BlockPos position, Direction face) {
                return flammability < 0 ? super.getFlammability(state, level, position, face) : flammability;
            }

            @Override
            public void appendHoverText(ItemStack stack, net.minecraft.world.level.BlockGetter context, List<Component> lines, TooltipFlag flag) {
                super.appendHoverText(stack, context, lines, flag);
                tooltip.forEach(key -> lines.add(Component.translatable(key)));
            }
        };
    }

    public static Block pressurePlate(BlockBehaviour.Properties properties, BlockSetType type, boolean mobsOnly, int light, int flammability, String... descriptions) {
        List<String> tooltip = List.of(descriptions);
        return new PressurePlateBlock(mobsOnly ? PressurePlateBlock.Sensitivity.MOBS : PressurePlateBlock.Sensitivity.EVERYTHING,
                properties.sound(switch (type) {
                    case OAK -> net.minecraft.world.level.block.SoundType.WOOD;
                    case IRON -> net.minecraft.world.level.block.SoundType.METAL;
                    case STONE -> net.minecraft.world.level.block.SoundType.STONE;
                })) {
            @Override
            public int getLightBlock(BlockState state, BlockGetter level, BlockPos position) {
                return light < 0 ? super.getLightBlock(state, level, position) : light;
            }

            @Override
            public int getFlammability(BlockState state, BlockGetter level, BlockPos position, Direction face) {
                return flammability < 0 ? super.getFlammability(state, level, position, face) : flammability;
            }

            @Override
            public void appendHoverText(ItemStack stack, net.minecraft.world.level.BlockGetter context, List<Component> lines, TooltipFlag flag) {
                super.appendHoverText(stack, context, lines, flag);
                tooltip.forEach(key -> lines.add(Component.translatable(key)));
            }

            @Override protected void playOnSound(net.minecraft.world.level.LevelAccessor level, BlockPos position) {
                level.playSound(null, position, type == BlockSetType.OAK ? net.minecraft.sounds.SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON : net.minecraft.sounds.SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON, net.minecraft.sounds.SoundSource.BLOCKS, .3F, type == BlockSetType.OAK ? .8F : .6F);
            }

            @Override protected void playOffSound(net.minecraft.world.level.LevelAccessor level, BlockPos position) {
                level.playSound(null, position, type == BlockSetType.OAK ? net.minecraft.sounds.SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF : net.minecraft.sounds.SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, net.minecraft.sounds.SoundSource.BLOCKS, .3F, type == BlockSetType.OAK ? .7F : .5F);
            }
        };
    }
}

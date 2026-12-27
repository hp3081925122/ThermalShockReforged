package com.hp.thermalshockreforged.content.status;

import java.util.Set;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;

final class PlayerStatusEffect extends MobEffect {
    enum Action { NONE, WARM, ANTITOXIN }
    private final Action action;
    private final boolean milk;

    PlayerStatusEffect(MobEffectCategory category, int color, Action action, boolean milk) {
        super(category, color);
        this.action = action;
        this.milk = milk;
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return action != Action.NONE;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (action == Action.WARM) entity.removeEffect(StatusContent.FROSTBITE.get());
        if (action == Action.ANTITOXIN) entity.removeEffect(MobEffects.POISON);
        return;
    }

    @Override
    public java.util.List<net.minecraft.world.item.ItemStack> getCurativeItems() {
        var cures = new java.util.ArrayList<net.minecraft.world.item.ItemStack>();
        if (milk) cures.add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MILK_BUCKET));
        return cures;
    }
}

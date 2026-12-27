package com.hp.thermalshockreforged.content.remainingcombat;

import java.util.Set;
import java.util.ArrayList;
import java.util.function.BiConsumer;
import com.hp.thermalshockreforged.content.status.LegacyEffectParticles;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.*;

public final class CryoCooldownVisual extends MobEffect {
    public CryoCooldownVisual() { super(MobEffectCategory.NEUTRAL, -1); }
    @Override public java.util.List<net.minecraft.world.item.ItemStack> getCurativeItems() {
        var cures = new java.util.ArrayList<net.minecraft.world.item.ItemStack>();
        return cures;
    }
    public static boolean tickClientEffects(LivingEntity entity, boolean internalCooldown, BiConsumer<MobEffectInstance, Boolean> updated) {
        if (!entity.getLevel().isClientSide || (!internalCooldown && !entity.hasEffect(RemainingCombatContent.CRYO_VISUAL.get()))) return false;
        for (var effect : new ArrayList<>(entity.getActiveEffects())) {
            boolean active = effect.tick(entity, () -> updated.accept(effect, true));
            if (active && effect.getDuration() % 600 == 0) updated.accept(effect, false);
        }
        boolean emit = entity.isInvisible() ? entity.getRandom().nextInt(15) == 0 : entity.getRandom().nextBoolean();
        if (emit) LegacyEffectParticles.emit(entity, 0xFFFFFF, internalCooldown ? 2 : 1, RemainingCombatContent.CRYO_VISUAL.get());
        return true;
    }
}

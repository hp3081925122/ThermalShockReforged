package com.hp.thermalshockreforged.content;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;


public final class ModDamageTypes {
    public static final String THERM_IFRAME_BYPASS = new ResourceLocation(ThermalShockReforged.MOD_ID, "therm_iframe_bypass").getPath();

    public static net.minecraft.world.damagesource.DamageSource source(String type) {
        return switch (type) {
            case "generic" -> net.minecraft.world.damagesource.DamageSource.GENERIC;
            case "explosion" -> net.minecraft.world.damagesource.DamageSource.explosion((net.minecraft.world.entity.LivingEntity) null);
            case "onFire" -> new net.minecraft.world.damagesource.DamageSource(type).setIsFire().setProjectile();
            default -> new net.minecraft.world.damagesource.DamageSource(type);
        };
    }

    public static net.minecraft.world.damagesource.DamageSource source(String type, net.minecraft.world.entity.Entity direct) {
        return source(type, direct, direct);
    }

    public static net.minecraft.world.damagesource.DamageSource source(String type, net.minecraft.world.entity.Entity direct, net.minecraft.world.entity.Entity owner) {
        if (direct == null && owner == null) return source(type);
        var damage = new net.minecraft.world.damagesource.IndirectEntityDamageSource(type, direct, owner);
        if ("generic".equals(type)) damage.bypassArmor();
        if ("indirectMagic".equals(type)) damage.bypassArmor().setMagic();
        return damage;
    }

    private ModDamageTypes() { }
}

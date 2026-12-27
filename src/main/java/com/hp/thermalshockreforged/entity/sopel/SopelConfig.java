package com.hp.thermalshockreforged.entity.sopel;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SopelConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue HEALTH, ARMOR, DAMAGE, SPEED, RESISTANCE, SERVITOR_HEALTH, SERVITOR_DAMAGE;
    public static final ForgeConfigSpec.IntValue SERVITOR_COOLDOWN;
    static {
        var builder = new ForgeConfigSpec.Builder();
        builder.push("highDirectorSopel");
        HEALTH = builder.comment("最大生命值 / Maximum health").defineInRange("maxHealth", 400D, 1D, 1024D);
        ARMOR = builder.comment("护甲 / Armor").defineInRange("armor", 12D, 0D, 30D);
        DAMAGE = builder.comment("技能基础攻击力 / Base attack damage").defineInRange("attackDamage", 3D, 0D, 2048D);
        SPEED = builder.comment("移动速度 / Movement speed").defineInRange("movementSpeed", 0D, 0D, 4D);
        RESISTANCE = builder.comment("击退抗性 / Knockback resistance").defineInRange("knockbackResistance", 1D, 0D, 1D);
        builder.pop();
        builder.push("protoiServitor");
        SERVITOR_HEALTH = builder.comment("仆从生命值 / Servitor health").defineInRange("maxHealth", 10D, 1D, 1024D);
        SERVITOR_DAMAGE = builder.comment("仆从冰弹基础攻击力 / Servitor ice bullet damage").defineInRange("attackDamage", 14D, 0D, 2048D);
        SERVITOR_COOLDOWN = builder.comment("弹幕冷却刻数 / Volley cooldown in ticks").defineInRange("cooldownTicks", 120, 49, 72000);
        builder.pop(); SPEC = builder.build();
    }
    private SopelConfig() { }
}

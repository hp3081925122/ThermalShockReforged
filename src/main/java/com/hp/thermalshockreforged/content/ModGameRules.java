package com.hp.thermalshockreforged.content;

import com.hp.thermalshockreforged.ThermalShockReforged;
import net.minecraft.world.level.GameRules;

public final class ModGameRules {
    public static final GameRules.Key<GameRules.BooleanValue> LOQENDIA_GENERATE_SPECIAL_STRUCTURES = GameRules.register(
            "loqendiaGenerateSpecialStructures", GameRules.Category.UPDATES, com.hp.thermalshockreforged.mixin.GameRuleAccess.invokeCreate(true));

    public static final GameRules.Key<GameRules.BooleanValue> LOQENDIA_ENFORCE_PROGRESSION = GameRules.register(
            "loqendiaEnforceProgression", GameRules.Category.UPDATES, com.hp.thermalshockreforged.mixin.GameRuleAccess.invokeCreate(true));
    private ModGameRules() { }
    public static void initialize() {
        ThermalShockReforged.LOGGER.debug("Thermal Shock Reforged gamerules initialized: loqendiaGenerateSpecialStructures, loqendiaEnforceProgression");
    }
}

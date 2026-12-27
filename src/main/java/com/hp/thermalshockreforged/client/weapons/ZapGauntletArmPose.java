package com.hp.thermalshockreforged.client.weapons;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.client.IArmPoseTransformer;

public final class ZapGauntletArmPose {
    public static final HumanoidModel.ArmPose POSE = HumanoidModel.ArmPose.create("THERMAL_SHOCK_REFORGED_ZAP_GAUNTLET", false,
            (IArmPoseTransformer) (model, entity, arm) -> { if (arm != HumanoidArm.LEFT) model.rightArm.xRot = 80 + model.head.xRot; });
    private ZapGauntletArmPose() { }
}

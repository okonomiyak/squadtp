package uk.iwaservice.squadtp.client;

import net.minecraft.client.model.HumanoidModel;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import uk.iwaservice.squadtp.item.AedItem;

/**
 * Custom two-handed arm pose for the AED, added through NeoForge enum extension
 * (META-INF/enumextensions.json, referenced from neoforge.mods.toml). Kept in its own class so that only
 * this proxy is loaded when the enum is extended.
 * Used for the holding arm only (the other arm is EMPTY and posed first), so it poses both arms.
 */
public final class AedArmPose {

    public static final EnumProxy<HumanoidModel.ArmPose> PROXY = new EnumProxy<>(HumanoidModel.ArmPose.class, true,
            (IArmPoseTransformer) (model, e, arm) -> {
                boolean charging = e.isUsingItem() && e.getUseItem().getItem() instanceof AedItem;
                // one paddle per hand: forward and slightly apart; charging brings the pads together
                float x = (charging ? -1.05f : -0.8f) + model.head.xRot * 0.3f;
                float yaw = charging ? 0.45f : 0.15f;
                model.rightArm.xRot = x;
                model.leftArm.xRot = x;
                model.rightArm.yRot = -yaw;
                model.leftArm.yRot = yaw;
                model.rightArm.zRot = 0f;
                model.leftArm.zRot = 0f;
            });

    private AedArmPose() {}
}

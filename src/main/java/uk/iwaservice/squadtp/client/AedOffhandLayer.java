package uk.iwaservice.squadtp.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import uk.iwaservice.squadtp.item.AedItem;

/** Third person: draws the APEX paddle in the hand that does not hold the AED (must be empty). */
public class AedOffhandLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    public AedOffhandLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p,
                       float limbSwing, float limbSwingAmount, float partialTick, float age, float netHeadYaw, float headPitch) {
        ItemStack main = p.getMainHandItem();
        ItemStack off = p.getOffhandItem();
        ItemStack aed;
        HumanoidArm arm;
        if (main.getItem() instanceof AedItem && off.isEmpty()) {
            aed = main;
            arm = p.getMainArm().getOpposite();
        } else if (off.getItem() instanceof AedItem && main.isEmpty()) {
            aed = off;
            arm = p.getMainArm();
        } else {
            return;
        }
        boolean left = arm == HumanoidArm.LEFT;
        ItemDisplayContext ctx = left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        Minecraft mc = Minecraft.getInstance();
        BakedModel aedModel = mc.getItemRenderer().getModel(aed, p.level(), p, p.getId());

        // same as vanilla ItemInHandLayer.renderArmWithItem, then the AED model's own third-person display transform
        pose.pushPose();
        getParentModel().translateToHand(arm, pose);
        pose.mulPose(Axis.XP.rotationDegrees(-90f));
        pose.mulPose(Axis.YP.rotationDegrees(180f));
        pose.translate((left ? -1 : 1) / 16f, 0.125f, -0.625f);
        aedModel.applyTransform(ctx, pose, left);
        pose.translate(-0.5f, -0.5f, -0.5f);
        DefibPaddlesItemRenderer.renderHeld(true, left, aed, pose,
                buffers.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}

package uk.iwaservice.squadtp.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import uk.iwaservice.squadtp.SquadTp;
import uk.iwaservice.squadtp.item.AedItem;

/**
 * NeoForge 1.21.1 / no GeckoLib.
 * Renders the two paddle models separately so they can rub against each other in first person.
 * - Register the 3 models in ModelEvent.RegisterAdditional (PAIR, STERNUM, APEX).
 * - Item model "item/defibrillator.json" uses parent builtin/entity.
 */
public class DefibPaddlesItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ModelResourceLocation PAIR = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(SquadTp.MODID, "item/defib_paddles"));
    public static final ModelResourceLocation STERNUM = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(SquadTp.MODID, "item/defib_sternum"));
    public static final ModelResourceLocation APEX = ModelResourceLocation.standalone(
            ResourceLocation.fromNamespaceAndPath(SquadTp.MODID, "item/defib_apex"));

    private static final float PX = 1f / 16f;      // one model unit in blocks
    private static final float PERIOD = 0.45f;     // seconds per rub cycle
    private static final float TOUCH = 2.2f;       // x offset (model units) where the contact faces meet
    private static final float APART = 5.0f;       // x offset when idle (paddles held apart)

    public DefibPaddlesItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));

        if (ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            // one paddle per hand: this is the holding hand's (STERNUM); AedOffhandLayer draws APEX in the other hand
            renderHeld(false, ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND, stack, pose, vc, light, overlay);
            return;
        }
        if (!ctx.firstPerson()) {                      // GUI, ground, fixed: both paddles together
            mc.getItemRenderer().renderModelLists(mc.getModelManager().getModel(PAIR), stack, light, overlay, pose, vc);
            return;
        }

        LocalPlayer p = mc.player;
        boolean using = p != null && p.isUsingItem() && p.getUseItem().is(stack.getItem());
        int ticks = using ? p.getTicksUsingItem() : 0;
        boolean rubbing = using && ticks < AedItem.CHARGE_TICKS;   // charging: rub
        boolean touching = using;                                   // charged: together and still
        float seconds = p == null ? 0f : (p.tickCount + mc.getTimer().getGameTimeDeltaPartialTick(false)) / 20f;
        float s = rubbing ? Mth.sin(seconds / PERIOD * Mth.TWO_PI) : 0f;
        float x = touching ? TOUCH : APART;
        float y = touching ? 0f : -0.8f;

        // sternum (right) and apex (left) move in opposite directions
        part(mc.getModelManager().getModel(STERNUM), stack, pose, vc, light, overlay, x, y + 1.8f * s, -0.7f * s, -3f * s);
        part(mc.getModelManager().getModel(APEX), stack, pose, vc, light, overlay, -x, y - 1.8f * s, 0.7f * s, 3f * s);
    }

    /**
     * Third person single paddle. Expects the pose after the display transform and translate(-0.5): the origin of
     * the display transform (the fist) is at (0.5,0.5,0.5). The handle centre (model units: x 8.8 sternum / 7.2 apex,
     * y 0.6, z 8) is moved onto the fist; the pad (sternum x=6.3, apex x=9.7) must face the body centre, which is
     * item -x for the right hand and +x for the left, so the model is turned 180 deg about the handle when it
     * would face outward.
     */
    public static void renderHeld(boolean apex, boolean leftHand, ItemStack stack, PoseStack pose,
                                  VertexConsumer vc, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        pose.pushPose();
        pose.translate(0.5f, 0.5f, 0.5f);
        if (apex != leftHand) pose.mulPose(Axis.YP.rotationDegrees(180f));
        pose.translate(-(apex ? 7.2f : 8.8f) * PX, -0.6f * PX, -8f * PX);
        mc.getItemRenderer().renderModelLists(mc.getModelManager().getModel(apex ? APEX : STERNUM), stack, light, overlay, pose, vc);
        pose.popPose();
    }

    private static void part(BakedModel model, ItemStack stack, PoseStack pose, VertexConsumer vc,
                             int light, int overlay, float x, float y, float z, float rotX) {
        pose.pushPose();
        pose.translate(x * PX, y * PX, z * PX);
        pose.translate(0.5f, 0.5f, 0.5f);
        pose.mulPose(Axis.XP.rotationDegrees(rotX));
        pose.translate(-0.5f, -0.5f, -0.5f);
        Minecraft.getInstance().getItemRenderer().renderModelLists(model, stack, light, overlay, pose, vc);
        pose.popPose();
    }
}

package com.factionclash.client;

import com.factionclash.FactionClash;
import com.factionclash.npc.FactionNpc;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

/**
 * Humanoid NPC renderer with faction skins, armour and held items; archers show the bow-draw pose, and an NPC using a
 * spyglass shows the player's spyglass pose (the arm raised to the eye, the spyglass at the eye), as
 * {@code PlayerRenderer.getArmPose} and {@code PlayerItemInHandLayer} show a player's: a mob renderer maps no use
 * animation to an arm pose by itself (the owner's answer of 2026-11-26).
 */
public class FactionNpcRenderer extends HumanoidMobRenderer<FactionNpc, PlayerModel<FactionNpc>> {
    public FactionNpcRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                ctx.getModelManager()));
        // the held items as a player's are drawn: a spyglass in use at the eye, not in the raised hand
        this.layers.removeIf(l -> l.getClass() == ItemInHandLayer.class);
        this.addLayer(new NpcItemInHandLayer(this, ctx.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(FactionNpc npc) {
        return ResourceLocation.fromNamespaceAndPath(FactionClash.MODID,
                "textures/entity/npc/" + npc.getFaction().id + "_" + Math.floorMod(npc.variant(), FactionNpc.VARIANTS) + ".png");
    }

    @Override
    public void render(FactionNpc npc, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
        PlayerModel<FactionNpc> m = getModel();
        HumanoidModel.ArmPose main = npc.isAiming() ? HumanoidModel.ArmPose.BOW_AND_ARROW
                : spyglassRaised(npc, InteractionHand.MAIN_HAND) ? HumanoidModel.ArmPose.SPYGLASS
                : (npc.getMainHandItem().isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM);
        HumanoidModel.ArmPose off = spyglassRaised(npc, InteractionHand.OFF_HAND) ? HumanoidModel.ArmPose.SPYGLASS
                : HumanoidModel.ArmPose.EMPTY;
        boolean rightHanded = npc.getMainArm() == HumanoidArm.RIGHT;
        m.rightArmPose = rightHanded ? main : off;
        m.leftArmPose = rightHanded ? off : main;
        super.render(npc, yaw, partialTicks, pose, buffers, light);
    }

    /**
     * Using a spyglass in {@code hand}: by the synced use flag and the item in that hand (not the use item, which a client
     * can miss when the item came into the hand in the same tick its use began), as {@code PlayerRenderer.getArmPose} reads
     * a player's use animation.
     */
    static boolean spyglassRaised(LivingEntity e, InteractionHand hand) {
        return e.isUsingItem() && e.getUsedItemHand() == hand && e.getItemInHand(hand).getUseAnimation() == UseAnim.SPYGLASS;
    }

    /**
     * The held items of {@link ItemInHandLayer}, but a spyglass in use is drawn at the eye as {@code PlayerItemInHandLayer}
     * draws a player's ({@code PlayerItemInHandLayer} takes only players).
     */
    static final class NpcItemInHandLayer extends ItemInHandLayer<FactionNpc, PlayerModel<FactionNpc>> {
        private final ItemInHandRenderer items;

        NpcItemInHandLayer(RenderLayerParent<FactionNpc, PlayerModel<FactionNpc>> parent, ItemInHandRenderer items) {
            super(parent, items);
            this.items = items;
        }

        @Override
        protected void renderArmWithItem(LivingEntity e, ItemStack stack, ItemDisplayContext context, HumanoidArm arm, PoseStack pose,
                                         MultiBufferSource buffers, int light) {
            InteractionHand hand = arm == e.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            if (!stack.isEmpty() && spyglassRaised(e, hand) && e.swingTime == 0) {
                // PlayerItemInHandLayer.renderArmWithSpyglass
                pose.pushPose();
                ModelPart head = getParentModel().getHead();
                float x = head.xRot;
                head.xRot = Mth.clamp(head.xRot, (float) (-Math.PI / 6), (float) (Math.PI / 2));
                head.translateAndRotate(pose);
                head.xRot = x;
                CustomHeadLayer.translateToHead(pose, false);
                boolean left = arm == HumanoidArm.LEFT;
                pose.translate((left ? -2.5F : 2.5F) / 16.0F, -0.0625F, 0.0F);
                items.renderItem(e, stack, ItemDisplayContext.HEAD, false, pose, buffers, light);
                pose.popPose();
                return;
            }
            super.renderArmWithItem(e, stack, context, arm, pose, buffers, light);
        }
    }
}

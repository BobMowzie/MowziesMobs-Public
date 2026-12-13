package com.bobmowzie.mowziesmobs.client.render.item;

import com.bobmowzie.mowziesmobs.client.model.armor.ModelGeomancerArmor;
import com.bobmowzie.mowziesmobs.client.render.entity.MowzieGeoArmorRenderer;
import com.bobmowzie.mowziesmobs.server.item.ItemGeomancerArmor;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class RenderGeomancerArmor extends MowzieGeoArmorRenderer<ItemGeomancerArmor> {
    private static final DataTicket<Float> CLOTH_ROT = DataTicket.create("mowziesmobs_geomancer_cloth_rot", Float.class);
    private static final DataTicket<Float> BACK_CLOTH_ROT = DataTicket.create("mowziesmobs_geomancer_back_cloth_rot", Float.class);

    public RenderGeomancerArmor() {
        super(new ModelGeomancerArmor());
    }

    @Override
    public RenderType getRenderType(HumanoidRenderState renderState, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }

    // The body bone carries beads, robe and belt; each armour piece draws it and shows only its own child.
    @Override
    public List<ArmorSegment> getSegmentsForSlot(HumanoidRenderState renderState, EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> List.of(ArmorSegment.HEAD, ArmorSegment.CHEST);
            case CHEST -> List.of(ArmorSegment.CHEST, ArmorSegment.RIGHT_ARM, ArmorSegment.LEFT_ARM);
            case LEGS -> List.of(ArmorSegment.CHEST, ArmorSegment.RIGHT_LEG, ArmorSegment.LEFT_LEG);
            case FEET -> List.of(ArmorSegment.RIGHT_FOOT, ArmorSegment.LEFT_FOOT);
            default -> List.of();
        };
    }

    @Override
    public void captureDefaultRenderState(ItemGeomancerArmor animatable, RenderData renderData, HumanoidRenderState renderState, float partialTick) {
        super.captureDefaultRenderState(animatable, renderData, renderState, partialTick);
        if (renderData.entity() instanceof Player player) {
            renderState.addGeckolibData(CLOTH_ROT, clothRot(player, partialTick));
            if (player instanceof AbstractClientPlayer clientPlayer) renderState.addGeckolibData(BACK_CLOTH_ROT, backClothRot(clientPlayer, partialTick));
        }
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<HumanoidRenderState> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        EquipmentSlot slot = renderPassInfo.getGeckolibData(CURRENT_SLOT);
        setVisible(snapshots, "prayer_beads", slot == EquipmentSlot.HEAD);
        setVisible(snapshots, "robes", slot == EquipmentSlot.CHEST);
        setVisible(snapshots, "belt", slot == EquipmentSlot.LEGS);

        Float clothRot = renderPassInfo.getGeckolibData(CLOTH_ROT);
        if (clothRot != null) snapshots.ifPresent("cloth", bone -> bone.setRotX(clothRot));
        Float backClothRot = renderPassInfo.getGeckolibData(BACK_CLOTH_ROT);
        if (backClothRot != null) snapshots.ifPresent("backCloth", bone -> bone.setRotX(backClothRot));
    }

    private static void setVisible(BoneSnapshots snapshots, String bone, boolean visible) {
        snapshots.ifPresent(bone, snapshot -> snapshot.skipRender(!visible).skipChildrenRender(!visible));
    }

    private static float clothRot(Player playerEntity, float partialTick) {
        boolean flag = playerEntity.getFallFlyingTicks() > 4;
        float f = 1.0F;
        if (flag) {
            f = (float)playerEntity.getDeltaMovement().lengthSqr();
            f = f / 0.2F;
            f = f * f * f;
        }

        if (f < 1.0F) {
            f = 1.0F;
        }

        boolean shouldSit = playerEntity.isPassenger();
        float f8_limbSwingAmount = 0.0F;
        float f5_limbSwing = 0.0F;
        if (!shouldSit && playerEntity.isAlive()) {
            f8_limbSwingAmount = playerEntity.walkAnimation.speed(partialTick);
            f5_limbSwing = playerEntity.walkAnimation.position(partialTick);
            if (playerEntity.isBaby()) {
                f5_limbSwing *= 3.0F;
            }

            if (f8_limbSwingAmount > 1.0F) {
                f8_limbSwingAmount = 1.0F;
            }
        }
        return Math.abs(Mth.cos(f5_limbSwing * 0.6662F + (float) Math.PI) * 2.0F * f8_limbSwingAmount * 0.5F / f) + f8_limbSwingAmount * 0.5f;
    }

    private static float backClothRot(AbstractClientPlayer playerEntity, float partialTick) {
        ClientAvatarState avatar = playerEntity.avatarState();
        double d0 = avatar.getInterpolatedCloakX(partialTick) - Mth.lerp((double)partialTick, playerEntity.xo, playerEntity.getX());
        double d1 = avatar.getInterpolatedCloakY(partialTick) - Mth.lerp((double)partialTick, playerEntity.yo, playerEntity.getY());
        double d2 = avatar.getInterpolatedCloakZ(partialTick) - Mth.lerp((double)partialTick, playerEntity.zo, playerEntity.getZ());
        float f = Mth.rotLerp(partialTick, playerEntity.yBodyRotO, playerEntity.yBodyRot);
        double d3 = (double)Mth.sin(f * ((float)Math.PI / 180F));
        double d4 = (double)(-Mth.cos(f * ((float)Math.PI / 180F)));
        float f1 = (float)d1 * 10.0F;
        f1 = Mth.clamp(f1, -6.0F, 32.0F);
        float f2 = (float)(d0 * d3 + d2 * d4) * 100.0F;
        f2 = Mth.clamp(f2, 0.0F, 150.0F);
        if (f2 < 0.0F) {
            f2 = 0.0F;
        }

        float f4 = avatar.getInterpolatedBob(partialTick);
        f1 += Mth.sin(avatar.getInterpolatedWalkDistance(partialTick) * 6.0F) * 32.0F * f4;
        if (playerEntity.isCrouching()) {
            f1 += 25.0F;
        }

        return 0 - (float) Math.toRadians(6.0F + f2 / 2.0F + f1);
    }
}

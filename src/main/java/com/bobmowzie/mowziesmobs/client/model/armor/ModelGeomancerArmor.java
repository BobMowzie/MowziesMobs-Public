package com.bobmowzie.mowziesmobs.client.model.armor;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.item.ItemGeomancerArmor;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieAnimationState;

import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieDataTickets;
import com.geckolib.model.GeoModel;

public class ModelGeomancerArmor extends GeoModel<ItemGeomancerArmor> {
    @Override
    public Identifier getModelResource(ItemGeomancerArmor object) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "geo/geomancer_armor.geo.json");
    }

    @Override
    public Identifier getTextureResource(ItemGeomancerArmor object) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/item/geomancer_armor.png");
    }

    @Override
    public Identifier getAnimationResource(ItemGeomancerArmor animatable) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "animations/empty.animation.json");
    }

    @Override
    public RenderType getRenderType(ItemGeomancerArmor animatable, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }

    @Override
    public void setCustomAnimations(ItemGeomancerArmor animatable, long instanceId, MowzieAnimationState<ItemGeomancerArmor> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        Entity entity = animationState.getData(MowzieDataTickets.ENTITY);
        if (entity instanceof Player playerEntity) {
            MowzieGeoBone cloth = getBone("cloth").orElse(null);
            MowzieGeoBone backCloth = getBone("backCloth").orElse(null);
            if (cloth != null) {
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

                boolean shouldSit = entity.isPassenger() && (entity.getVehicle() != null && entity.getVehicle().shouldRiderSit());
                float f8_limbSwingAmount = 0.0F;
                float f5_limbSwing = 0.0F;
                if (!shouldSit && entity.isAlive()) {
                    f8_limbSwingAmount = playerEntity.walkAnimation.speed(animationState.renderState().getPartialTick());
                    f5_limbSwing = playerEntity.walkAnimation.position(animationState.renderState().getPartialTick());
                    if (playerEntity.isBaby()) {
                        f5_limbSwing *= 3.0F;
                    }

                    if (f8_limbSwingAmount > 1.0F) {
                        f8_limbSwingAmount = 1.0F;
                    }
                }
                cloth.setRotX(Math.abs(Mth.cos(f5_limbSwing * 0.6662F + (float) Math.PI) * 2.0F * f8_limbSwingAmount * 0.5F / f) + f8_limbSwingAmount * 0.5f);
            }

            if (backCloth != null) {
                double d0 = Mth.lerp((double)animationState.renderState().getPartialTick(), playerEntity.xCloakO, playerEntity.xCloak) - Mth.lerp((double)animationState.renderState().getPartialTick(), playerEntity.xo, playerEntity.getX());
                double d1 = Mth.lerp((double)animationState.renderState().getPartialTick(), playerEntity.yCloakO, playerEntity.yCloak) - Mth.lerp((double)animationState.renderState().getPartialTick(), playerEntity.yo, playerEntity.getY());
                double d2 = Mth.lerp((double)animationState.renderState().getPartialTick(), playerEntity.zCloakO, playerEntity.zCloak) - Mth.lerp((double)animationState.renderState().getPartialTick(), playerEntity.zo, playerEntity.getZ());
                float f = Mth.rotLerp(animationState.renderState().getPartialTick(), playerEntity.yBodyRotO, playerEntity.yBodyRot);
                double d3 = (double)Mth.sin(f * ((float)Math.PI / 180F));
                double d4 = (double)(-Mth.cos(f * ((float)Math.PI / 180F)));
                float f1 = (float)d1 * 10.0F;
                f1 = Mth.clamp(f1, -6.0F, 32.0F);
                float f2 = (float)(d0 * d3 + d2 * d4) * 100.0F;
                f2 = Mth.clamp(f2, 0.0F, 150.0F);
                float f3 = (float)(d0 * d4 - d2 * d3) * 100.0F;
                f3 = Mth.clamp(f3, -20.0F, 20.0F);
                if (f2 < 0.0F) {
                    f2 = 0.0F;
                }

                float f4 = Mth.lerp(animationState.renderState().getPartialTick(), playerEntity.oBob, playerEntity.bob);
                f1 += Mth.sin(Mth.lerp(animationState.renderState().getPartialTick(), playerEntity.walkDistO, playerEntity.walkDist) * 6.0F) * 32.0F * f4;
                if (playerEntity.isCrouching()) {
                    f1 += 25.0F;
                }

                backCloth.setRotX(0 - (float) Math.toRadians(6.0F + f2 / 2.0F + f1));
//                backCloth.setRotZ((float) Math.toRadians(f3 / 2.0F));
//                backCloth.setRotY((float) Math.toRadians(180.0F - f3 / 2.0F));
            }
        }
    }
}

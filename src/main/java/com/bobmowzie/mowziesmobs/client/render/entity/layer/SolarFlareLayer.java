package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.render.MMRenderType;
import com.bobmowzie.mowziesmobs.client.render.entity.RenderSunstrike;
import com.bobmowzie.mowziesmobs.client.render.entity.RenderUmvuthi;
import com.bobmowzie.mowziesmobs.client.render.entity.player.GeckoRenderPlayer;
import com.bobmowzie.mowziesmobs.server.ability.AbilityHandler;
import com.bobmowzie.mowziesmobs.server.ability.abilities.player.heliomancy.SolarFlareAbility;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector4f;

public class SolarFlareLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private GeckoRenderPlayer renderPlayerAnimated;

    public SolarFlareLayer(GeckoRenderPlayer entityRendererIn) {
        super(entityRendererIn);
        renderPlayerAnimated = entityRendererIn;
    }

    @Override
    public void submit(PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn, AvatarRenderState state, float yRot, float xRot) {
        Entity entity = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(state.id);
        if (!(entity instanceof Player player)) return;
        float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        SolarFlareAbility ability = (SolarFlareAbility) AbilityHandler.INSTANCE.getAbility(player, AbilityHandler.SOLAR_FLARE_ABILITY);
        if (ability != null && ability.isUsing() && ability.getTicksInUse() > RenderUmvuthi.BURST_START_FRAME && ability.getTicksInUse() < RenderUmvuthi.BURST_START_FRAME + RenderUmvuthi.BURST_FRAME_COUNT - 1) {
            MowzieGeoBone bone = renderPlayerAnimated.getAnimatedPlayerModel().getMowzieBone("Body");
            Vector4f vecTranslation = new Vector4f(0, 0, 0, 1);
            vecTranslation.mul(bone.getWorldSpaceMatrix());
            PoseStack newMatrixStack = new PoseStack();
            newMatrixStack.translate(vecTranslation.x(), vecTranslation.y(), vecTranslation.z());
            newMatrixStack.scale(0.8f, 0.8f, 0.8f);
            float tick = ability.getTicksInUse() - RenderUmvuthi.BURST_START_FRAME + partialTicks;
            collector.submitCustomGeometry(newMatrixStack, MMRenderType.getSolarFlare(RenderSunstrike.TEXTURE), (pose, ivertexbuilder) -> RenderUmvuthi.drawBurst(pose.pose(), pose.normal(), ivertexbuilder, tick, packedLightIn));
        }
    }
}

package com.bobmowzie.mowziesmobs.platform.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Posted per hand from {@code FirstPersonHandsAndItemsRendererMixin}. Cancel to skip vanilla's arm and item. */
public class RenderHandEvent extends Event {
    private final InteractionHand hand;
    private final PoseStack poseStack;
    private final SubmitNodeCollector submitNodeCollector;
    private final int packedLight;
    private final float partialTick;
    private final float interpolatedPitch;
    private final float swingProgress;
    private final float equipProgress;
    private final ItemStack stack;
    private final PlayerRenderState playerState;
    private final FirstPersonHandsAndItemsRenderState handsState;

    public RenderHandEvent(InteractionHand hand, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight, float partialTick, float interpolatedPitch, float swingProgress, float equipProgress, ItemStack stack, PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState) {
        this.hand = hand;
        this.poseStack = poseStack;
        this.submitNodeCollector = submitNodeCollector;
        this.packedLight = packedLight;
        this.partialTick = partialTick;
        this.interpolatedPitch = interpolatedPitch;
        this.swingProgress = swingProgress;
        this.equipProgress = equipProgress;
        this.stack = stack;
        this.playerState = playerState;
        this.handsState = handsState;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public SubmitNodeCollector getSubmitNodeCollector() {
        return submitNodeCollector;
    }

    public int getPackedLight() {
        return packedLight;
    }

    public float getPartialTick() {
        return partialTick;
    }

    public float getInterpolatedPitch() {
        return interpolatedPitch;
    }

    public float getSwingProgress() {
        return swingProgress;
    }

    public float getEquipProgress() {
        return equipProgress;
    }

    public ItemStack getItemStack() {
        return stack;
    }

    /** 26.x render states the vanilla hand renderer needs; not in NeoForge's event. */
    public PlayerRenderState getPlayerState() {
        return playerState;
    }

    public FirstPersonHandsAndItemsRenderState getHandsState() {
        return handsState;
    }
}

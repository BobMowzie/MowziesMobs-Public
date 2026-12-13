package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.bobmowzie.mowziesmobs.client.render.entity.state.MowzieLivingRenderState;
import com.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ItemLayer<T extends LivingEntity, M extends EntityModel<? super MowzieLivingRenderState<T>>> extends RenderLayer<MowzieLivingRenderState<T>, M> {
    private AdvancedModelRenderer modelRenderer;
    private final Item item;
    private ItemStack itemstack;
    private ItemDisplayContext transformType;
    private final ItemStackRenderState itemState = new ItemStackRenderState();

    public ItemLayer(RenderLayerParent<MowzieLivingRenderState<T>, M> renderer, AdvancedModelRenderer modelRenderer, Item item, ItemDisplayContext transformType) {
        super(renderer);
        this.item = item;
        this.modelRenderer = modelRenderer;
        this.transformType = transformType;
    }

    @Override
    public void submit(PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn, MowzieLivingRenderState<T> state, float yRot, float xRot) {
        if (!modelRenderer.showModel || modelRenderer.isHidden()) return;
        matrixStackIn.pushPose();
        MowzieRenderUtils.matrixStackFromModel(matrixStackIn, getModelRenderer());
        Minecraft.getInstance().getItemModelResolver().updateForLiving(itemState, getItemstack(), transformType, state.entity);
        itemState.submit(matrixStackIn, collector, packedLightIn, OverlayTexture.NO_OVERLAY, state.outlineColor);
        matrixStackIn.popPose();
    }

    // Renderers are built on the first resource reload, before item components are bound.
    public ItemStack getItemstack() {
        if (itemstack == null) itemstack = item.getDefaultInstance();
        return itemstack;
    }

    public void setItemstack(ItemStack itemstack) {
        this.itemstack = itemstack;
    }

    public AdvancedModelRenderer getModelRenderer() {
        return modelRenderer;
    }

    public void setModelRenderer(AdvancedModelRenderer modelRenderer) {
        this.modelRenderer = modelRenderer;
    }
}

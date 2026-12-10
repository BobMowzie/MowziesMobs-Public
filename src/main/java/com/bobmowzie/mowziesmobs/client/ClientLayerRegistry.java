package com.bobmowzie.mowziesmobs.client;

import com.bobmowzie.mowziesmobs.client.render.entity.FrozenRenderHandler;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.SunblockLayer;
import com.bobmowzie.mowziesmobs.client.render.entity.player.GeckoPlayer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EntityTypes;

/** Fabric fires the callback for every living entity renderer, player skins included. Called from {@link com.bobmowzie.mowziesmobs.MMClient}. */
public class ClientLayerRegistry {
    public static void register() {
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (entityType != EntityTypes.ENDER_DRAGON) addLayers(renderer);
            if (entityType == EntityTypes.PLAYER) GeckoPlayer.GeckoPlayerThirdPerson.initRenderer(context);
        });
    }

    private static <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void addLayers(LivingEntityRenderer<?, S, M> renderer) {
        renderer.addLayer(new FrozenRenderHandler.LayerFrozen<>(renderer));
        renderer.addLayer(new SunblockLayer<>(renderer));
    }
}

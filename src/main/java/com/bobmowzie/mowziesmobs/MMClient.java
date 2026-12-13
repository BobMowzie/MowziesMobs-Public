package com.bobmowzie.mowziesmobs;

import com.bobmowzie.mowziesmobs.client.render.item.WroughtHelmArmorRenderer;
import com.bobmowzie.mowziesmobs.server.item.ItemHandler;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import com.bobmowzie.mowziesmobs.server.ability.AbilityClientEventHandler;
import com.bobmowzie.mowziesmobs.client.particle.ParticleHandler;
import com.bobmowzie.mowziesmobs.client.particle.util.AdvancedParticleGroup;
import com.bobmowzie.mowziesmobs.client.ClientEventBusSubscriber;
import com.bobmowzie.mowziesmobs.client.ClientEventHandler;
import com.bobmowzie.mowziesmobs.client.render.entity.FrozenRenderHandler;
import com.bobmowzie.mowziesmobs.client.ClientLayerRegistry;
import com.bobmowzie.mowziesmobs.client.model.LayerHandler;
import com.bobmowzie.mowziesmobs.platform.event.MMClientEvents;
import com.bobmowzie.mowziesmobs.server.config.ConfigHandler;
import com.bobmowzie.mowziesmobs.server.message.NetworkHandler;
import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleGroupRegistry;
import net.neoforged.fml.config.ModConfig;

public final class MMClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ConfigRegistry.INSTANCE.register(MMCommon.MODID, ModConfig.Type.CLIENT, ConfigHandler.CLIENT_CONFIG);

        NetworkHandler.registerClient();
        MMClientEvents.init();
        MMClientEvents.RENDER_FRAME_POST.register(AbilityClientEventHandler::onRenderTick);
        ClientEventHandler.register();
        MMClientEvents.RENDER_HAND.register(FrozenRenderHandler::onRenderHand);
        ParticleHandler.registerParticles();
        ParticleGroupRegistry.register(AdvancedParticleGroup.RENDER_TYPE, AdvancedParticleGroup::new);

        LayerHandler.registerLayers();
        ClientLayerRegistry.register();
        ClientEventBusSubscriber.onClientSetup();
        ClientEventBusSubscriber.onRegisterMenuScreens();
        ArmorRenderer.register(WroughtHelmArmorRenderer::new, ItemHandler.WROUGHT_HELMET.get());
    }
}

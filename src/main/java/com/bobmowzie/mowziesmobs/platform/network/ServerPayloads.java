package com.bobmowzie.mowziesmobs.platform.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

import java.util.function.BiConsumer;

public final class ServerPayloads {
    private ServerPayloads() {
    }

    public static <T extends CustomPacketPayload> void receive(CustomPacketPayload.Type<T> type, BiConsumer<T, IPayloadContext> handler) {
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.accept(payload, new IPayloadContext() {
            @Override
            public void enqueueWork(Runnable work) {
                context.server().execute(work);
            }

            @Override
            public Player player() {
                return context.player();
            }
        }));
    }
}

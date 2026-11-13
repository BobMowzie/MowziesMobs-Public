package com.bobmowzie.mowziesmobs.platform.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

import java.util.function.BiConsumer;

/** Client half of the payload stand-ins. Only load from the client entrypoint. */
public final class ClientPayloads {
    private ClientPayloads() {
    }

    public static void init() {
        PacketDistributor.serverSender = ClientPlayNetworking::send;
    }

    public static <T extends CustomPacketPayload> void receive(CustomPacketPayload.Type<T> type, BiConsumer<T, IPayloadContext> handler) {
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.accept(payload, new IPayloadContext() {
            @Override
            public void enqueueWork(Runnable work) {
                context.client().execute(work);
            }

            @Override
            public Player player() {
                return context.player();
            }
        }));
    }
}

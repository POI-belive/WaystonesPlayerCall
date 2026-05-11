package com.nekocoffee.waystonesplayercall.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModNetworking {
    private static final String NETWORK_VERSION = "1";

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(NETWORK_VERSION);
        registrar.playToServer(
                ServerboundTeleportToPlayerPacket.TYPE,
                ServerboundTeleportToPlayerPacket.STREAM_CODEC,
                ServerboundTeleportToPlayerPacket::handle
        );
        registrar.playToServer(
                ServerboundSetTeleportRequestModePacket.TYPE,
                ServerboundSetTeleportRequestModePacket.STREAM_CODEC,
                ServerboundSetTeleportRequestModePacket::handle
        );
    }
}

package io.github.joruughen.xaerocomplement.network;

import io.github.joruughen.xaerocomplement.XaeroComplement;
import io.github.joruughen.xaerocomplement.client.ClientMarkerStore;
import io.github.joruughen.xaerocomplement.common.StructureMarker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.List;

public final class ModNetwork {
    private static final String VERSION = "3";
    private static SimpleChannel channel;

    public static void init() {
        // A missing channel is accepted on both sides: players without the mod can join, and this client can join
        // other servers.
        channel = NetworkRegistry.newSimpleChannel(XaeroComplement.id("main"), () -> VERSION,
                NetworkRegistry.acceptMissingOr(VERSION), NetworkRegistry.acceptMissingOr(VERSION));
        channel.messageBuilder(SyncMarkersPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncMarkersPacket::encode)
                .decoder(SyncMarkersPacket::decode)
                // ClientMarkerStore must stay free of client-only types: servers load this class too.
                .consumerMainThread((packet, context) ->
                        ClientMarkerStore.accept(packet.replace(), packet.showInWorld(), packet.showOnMinimap(),
                                packet.markers()))
                .add();
    }

    public static void send(ServerPlayer player, boolean replace, boolean showInWorld, boolean showOnMinimap,
                            List<StructureMarker> markers) {
        if (!channel.isRemotePresent(player.connection.connection)) {
            return;
        }
        for (SyncMarkersPacket packet : SyncMarkersPacket.split(replace, showInWorld, showOnMinimap, markers)) {
            channel.send(PacketDistributor.PLAYER.with(() -> player), packet);
        }
    }

    private ModNetwork() {
    }
}

package io.github.joruughen.xaerocomplement.network;

import io.github.joruughen.xaerocomplement.XaeroComplement;
import io.github.joruughen.xaerocomplement.client.ClientMarkerStore;
import io.github.joruughen.xaerocomplement.common.StructureMarker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

import java.util.List;

public final class ModNetwork {
    private static SimpleChannel channel;

    public static void init() {
        channel = ChannelBuilder.named(XaeroComplement.id("main"))
                .networkProtocolVersion(2)
                // Neither side requires the other: players without the mod can join, and this client can join other servers.
                .optional()
                .simpleChannel();
        channel.messageBuilder(SyncMarkersPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(SyncMarkersPacket.STREAM_CODEC.cast())
                // ClientMarkerStore must stay free of client-only types: servers load this class too.
                .consumerMainThread((packet, context) -> ClientMarkerStore.accept(packet.replace(), packet.showInWorld(), packet.markers()))
                .add();
        channel.build();
    }

    public static void send(ServerPlayer player, boolean replace, boolean showInWorld, List<StructureMarker> markers) {
        if (!channel.isRemotePresent(player.connection.getConnection())) {
            return;
        }
        for (SyncMarkersPacket packet : SyncMarkersPacket.split(replace, showInWorld, markers)) {
            channel.send(packet, PacketDistributor.PLAYER.with(player));
        }
    }

    private ModNetwork() {
    }
}

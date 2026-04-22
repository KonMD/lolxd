package pro.cyrent.anticheat.util.version;

import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;

public final class PacketCompatibility {

    private PacketCompatibility() {
    }

    public static boolean isClientConfirmation(PacketTypeCommon packetType) {
        return packetType == PacketType.Play.Client.WINDOW_CONFIRMATION
                || packetType == PacketType.Play.Client.PONG;
    }

    public static boolean isServerConfirmation(PacketTypeCommon packetType) {
        return packetType == PacketType.Play.Server.WINDOW_CONFIRMATION
                || packetType == PacketType.Play.Server.PING;
    }
}

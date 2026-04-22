package pro.cyrent.anticheat.api.check.impl.movement.disabler;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientKeepAlive;
import pro.cyrent.anticheat.api.check.*;

@CheckInformation(
        name = "Disabler",
        checkNameEnum = CheckName.DISABLER,
        checkType = CheckType.MOVEMENT,
        description = "Spoofed player Keep Alive Packets",
        punishmentVL = 10.0,
        experimental = true,
        punishable = false,
        enabled = false,
        state = CheckState.DEV)

public class DisablerA extends Check {
    public void handle(PacketReceiveEvent event) {
        if (event.getPacketType() == PacketType.Play.Client.KEEP_ALIVE) {
            WrapperPlayClientKeepAlive keepAlive = new WrapperPlayClientKeepAlive(event);

            if (keepAlive.getId() == 0L) {
                this.fail("DisablerA");
            }
        }
    }
}

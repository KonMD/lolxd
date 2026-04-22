package pro.cyrent.anticheat.api.check.impl.combat.aimanalysis;


import pro.cyrent.anticheat.api.check.*;
import pro.cyrent.anticheat.impl.events.PacketEvent;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;

@CheckInformation(
        name = "Analysis",
        subName = "E",
        checkType = CheckType.COMBAT,
        checkNameEnum = CheckName.AIM_ANALYSIS,
        punishable = false,
        experimental = true,
        enabled = false,
        description = "Bot system removed - check disabled",
        state = CheckState.ALPHA)
public class AnalysisE extends Check {

    private double threshold;

    @Override
    public void onPacket(PacketEvent event) {

        if (event.getPacketReceiveEvent() == null) return;

        if (event.isMovement()) {

            WrapperPlayClientPlayerFlying flying = new WrapperPlayClientPlayerFlying(event.getPacketReceiveEvent());

            if (!flying.hasRotationChanged()) return;

            if (getData().getMovementProcessor().getDeltaXZ() > 0.07
                    && getData().getMovementProcessor().getDeltaXZ() < 1) {
                // Bot system removed - check disabled
                this.threshold -= Math.min(this.threshold, .5);
            }
        }
    }
}
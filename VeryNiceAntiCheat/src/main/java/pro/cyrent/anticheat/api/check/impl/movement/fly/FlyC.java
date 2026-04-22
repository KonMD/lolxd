package pro.cyrent.anticheat.api.check.impl.movement.fly;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import pro.cyrent.anticheat.api.check.*;
import pro.cyrent.anticheat.impl.Buffer;
import pro.cyrent.anticheat.impl.ExemptType;
import pro.cyrent.anticheat.impl.positions.PositionUpdate;

@CheckInformation(
        name = "Fly",
        subName = "C",
        checkType = CheckType.MOVEMENT,
        checkNameEnum = CheckName.FLY,
        description = "Checks for invalid step motions and fall motions",
        punishmentVL = 10.0,
        experimental = true,
        punishable = false,
        enabled = false,
        state = CheckState.PRE_BETA)
public class FlyC extends Check {

    private Buffer buffer = new Buffer();

    public void handle(final PositionUpdate update) {
        final boolean ground = update.isOnGround();
        final Player player = data.getPlayer();

        final boolean startedFalling = update.getDeltaY() <= 0.2 && !ground;
        final boolean invalid = !ground && !update.isLastOnGround() && update.getDeltaY() >= update.getLastDeltaY() && startedFalling;

        final boolean modifierJump = player.hasPotionEffect(PotionEffectType.JUMP);
        final double deltaY = update.getDeltaY();

        final boolean exempt = this.isExempt(
                ExemptType.VEHICLE,
                ExemptType.PISTON,
                ExemptType.BOAT,
                ExemptType.SLIME,
                ExemptType.CHUNK
        );

        if (deltaY > 0.6f && ground && !exempt) {
            this.fail(String.format("dY: %s", deltaY));
        }

        if (invalid && !exempt) {
            if (this.getData().increase() > 2) {
                this.fail("invalid fall motion");
            }
        } else {
            this.buffer.decreaseBy(0.125f);
        }
    }

    private boolean isExempt(ExemptType... types) {
        for (ExemptType type : types) {
            if (type.isEnabled()) {
                return true;
            }
        }
        return false;
    }
}
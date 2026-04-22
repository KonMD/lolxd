package pro.cyrent.anticheat.api.check.impl.movement.speed;

import pro.cyrent.anticheat.Anticheat;
import pro.cyrent.anticheat.api.check.*;
import pro.cyrent.anticheat.api.check.data.PredictionData;

@CheckInformation(
        name = "Speed",
        checkNameEnum = CheckName.SPEED,
        checkType = CheckType.MOVEMENT,
        description = "Detects invalid horizontal movements based off predictions",
        state = CheckState.PRE_RELEASE)
public class SpeedA extends Check {

    private static final int USE_EXEMPT_TICKS = 6; // short window for forward-hit spam
    private static final int SPRINT_USE_EXEMPT_TICKS = 10; // larger window when sprinting + hitting
    private static final int SPRINT_HIT_EXEMPT_TICKS = 30; // even larger window for sprint+W+hit (increased for better coverage)
    private double threshold;
    private boolean secondChance;
    private double bypass, waterBypassCheck;
    private int exemptTicks;

    @Override
    public void onPrediction(PredictionData data) {

        int airTicks = getData().getMovementProcessor().getAirTicks();
        int groundTicks = getData().getMovementProcessor().getGroundTicks();

        boolean invalid = data.isInvalid();

        if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                .getUniqueId().toString().equals(getData().getUuid().toString())) {
            Anticheat.INSTANCE.getCheckPacketLog().add(
                    "Speed A Pre Data: " + invalid + " "
                            + getData().getMovementProcessor().getDeltaXZ() + "\n");
        }

        if (!exempt(data) && invalid) {

            this.getData().getSetBackProcessor().setLastInvalidTick(50);

            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                    .getUniqueId().toString().equals(getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add(
                        "Speed A fail: " + this.threshold + ", offset: " + data.getOffset());
            }


            if (++this.threshold > 5) {

                this.fail("offset=" + data.getOffset(),
                        "airTicks=" + airTicks,
                        "groundTicks=" + groundTicks,
                        "velocityTick=" + data.getVelocityTick(),
                        "yaw=" + getData().getHorizontalProcessor().getYaw(),
                        "using=" + data.getData().isUsing(),
                        "sprint=" + data.getData().isSprint(),
                        "jump=" + data.getData().isJump(),
                        "slowDown=" + data.getData().isHitSlowdown(),
                        "sneak=" + data.getData().isSneaking(),
                        "strafe=" + data.getData().getStrafe(),
                        "forward=" + data.getData().getForward(),
                        "pastMotion=" + data.getPastMotion(),
                        "motion=" + data.getDeltaXZ(),
                        "rotationTick=" + getData().getMovementProcessor().getRotatingTicks(),
                        "fastMath=" + data.isFastMath(),
                        "omniSprint="+data.getData().isOmniSprinting());
            }
        } else {
            this.threshold -= Math.min(this.threshold, 0.005);
        }
    }

    private boolean exempt(PredictionData data) {
        // Stronger exemption for attack spam while moving forward, including sprinting.
        if (data != null && data.getData() != null) {
            boolean using = data.getData().isUsing();
            boolean hitSlow = data.getData().isHitSlowdown();
            boolean sprint = data.getData().isSprint() || data.getData().isOmniSprinting();

            // Use MovementProcessor helpers to detect "holding W" and "sprinting while holding W".
            boolean holdingForward = getData().getMovementProcessor().isHoldingForward();
            boolean sprintAndHoldingForward = getData().getMovementProcessor().isSprintingAndHoldingForward();

            // Check if player recently attacked an entity (more reliable than isUsing() for entity attacks)
            boolean recentlyAttacked = getData().getCombatProcessor().getLastUseEntityTimer().getDelta() < 10;
            boolean veryRecentAttack = getData().getCombatProcessor().getLastUseEntityTimer().getDelta() < 3;

            /*
             * Strong sprint + W + hit exemption:
             * - If player is sprinting and holding forward, and either:
             *   1. They are currently using/attacking (isUsing), OR
             *   2. They recently attacked an entity (within 10 ticks)
             *   Then grant a large exempt window and reset threshold to avoid false positives.
             * - This covers both item usage and entity attacks while sprinting forward.
             */
            if (sprintAndHoldingForward && (using || recentlyAttacked)) {
                this.exemptTicks = Math.max(this.exemptTicks, SPRINT_HIT_EXEMPT_TICKS);
                this.threshold = 0; // reset threshold so prior accumulations don't trigger immediately
                if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                        .getUniqueId().toString().equals(getData().getUuid().toString())) {
                    Anticheat.INSTANCE.getCheckPacketLog().add("Speed A Exempt: sprint+W+hit (sprint=true, using=" + using + ", recentAttack=" + recentlyAttacked + ")\n");
                }
                return true;
            }

            // Extended exemption for very recent attacks while sprinting forward (covers edge cases)
            if (sprintAndHoldingForward && veryRecentAttack) {
                this.exemptTicks = Math.max(this.exemptTicks, SPRINT_HIT_EXEMPT_TICKS);
                this.threshold = Math.max(0, this.threshold - 0.5); // reduce threshold more aggressively
                if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                        .getUniqueId().toString().equals(getData().getUuid().toString())) {
                    Anticheat.INSTANCE.getCheckPacketLog().add("Speed A Exempt: sprint+W+veryRecentAttack\n");
                }
                return true;
            }

            // Fallback: existing forward-hit exemption (non-sprint or hit slowdown) using holdingForward.
            if (using && (hitSlow || sprint) && holdingForward) {
                int setTicks = sprint ? SPRINT_USE_EXEMPT_TICKS : USE_EXEMPT_TICKS;
                this.exemptTicks = Math.max(this.exemptTicks, setTicks);
                if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                        .getUniqueId().toString().equals(getData().getUuid().toString())) {
                    Anticheat.INSTANCE.getCheckPacketLog().add("Speed A Exempt: forward-hit spam (sprint=" + sprint + ")\n");
                }
                return true;
            }

            // Additional fallback: sprinting + holding forward + recent attack (even if not using item)
            if (sprint && holdingForward && recentlyAttacked) {
                this.exemptTicks = Math.max(this.exemptTicks, SPRINT_USE_EXEMPT_TICKS);
                this.threshold = Math.max(0, this.threshold - 0.25); // reduce threshold
                if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                        .getUniqueId().toString().equals(getData().getUuid().toString())) {
                    Anticheat.INSTANCE.getCheckPacketLog().add("Speed A Exempt: sprint+forward+recentAttack fallback\n");
                }
                return true;
            }
        }

        if (getData().getMovementProcessor().getPositionTicks() < 7
                || getData().isBedrock()
                || getData().getCollisionProcessor().getNearBoatTicks() > 0
                || getData().getMovementProcessor().getLastFlightTimer().getDelta() < 20
                && getData().getMovementProcessor().getLastFlightTimer().isSet()
                || getData().getCollisionWorldProcessor().getSoulSandTicks() > 0
                || getData().getCollisionWorldProcessor().getPistionTicks() > 0
                || getData().getActionProcessor().getLastVehicleTimer().getDelta() < 20
                || getData().getHorizontalProcessor().getLastSetBackTimer().getDelta() < 10
                || getData().getActionProcessor().isTeleportingV2()
                || getData().getActionProcessor().getRespawnTimer().getDelta() < 10
                && getData().getActionProcessor().getRespawnTimer().isSet()
                || getData().getPotionProcessor().getSpeedPotionAmplifier() > 100
                || getData().getPotionProcessor().getSpeedPotionAmplifier() == 0 && getData().getPotionProcessor().isSpeedPotion()
                || getData().getPotionProcessor().getSlownessAmplifier() == 0 && getData().getPotionProcessor().isSlownessPotion()
                || getData().getLastExplosionTimer().hasNotPassed(40)
                && getData().getLastExplosionTimer().isSet()
                || getData().getCollisionProcessor().getLiquidTicks() > 0
                || getData().getPotionProcessor().getInvalidPotionAmpliferTicks() <= 40
                || getData().getCollisionWorldProcessor().isCollidingHorizontal()
                || getData().getCollisionWorldProcessor().isClimbing()
                || getData().getPistonUpdateTimer().getDelta() < 3 && getData().getPistonUpdateTimer().isSet()
                || getData().getHorizontalProcessor().getVelocitySimulator()
                .getLastVelocitySimulatedTimer().getDelta() < 10
                && getData().getHorizontalProcessor().getVelocitySimulator().getLastVelocitySimulatedTimer().isSet()
                || getData().getCollisionProcessor()
                .getLastEnderDragonNearTimer().hasNotPassed(20)
                || getData().getActionProcessor().getLastVehicleTimer().hasNotPassed(5)) {


            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                    .getUniqueId().toString().equals(getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add(
                        "Speed A Return Type A\n"
                                + "tp="+getData().getActionProcessor().isTeleportingV2()
                                + "\nsetback="+ (getData().getSetBackProcessor().getSetBackTick() > 0)
                                + "\ncollide-horizontal="+ getData().getCollisionWorldProcessor().isCollidingHorizontal()
                                + "\npotion="+(getData().getPotionProcessor().getInvalidPotionAmpliferTicks() <= 40));
            }
            return true;
        }

        if (getData().getPotionProcessor().isSpeedPotion()
                && getData().getPotionProcessor().getSpeedPotionTicks() < 1
                || !getData().getPotionProcessor().isSpeedPotion()
                && getData().getPotionProcessor().getSpeedPotionTicks() > 0
                || getData().getPotionProcessor().isJumpPotion()
                && getData().getPotionProcessor().getJumpPotionTicks() < 1
                || !getData().getPotionProcessor().isJumpPotion()
                && getData().getPotionProcessor().getJumpPotionTicks() > 0) {
            this.exemptTicks = 2;
            return true;
        }

        if (getData().getPotionProcessor().getSpeedPotionAmplifier()
                != getData().getPotionProcessor().getLastSpeedAmplifer()) {
            this.exemptTicks = 2;
            return true;
        }

        if (this.exemptTicks-- > 0) {
            return true;
        }

        //todo: fix block switching off and on causing falses, specifically slime, but ice can do it too
        if (getData().getCollisionWorldProcessor().getSlimeTicks() > 0
                || getData().getCollisionWorldProcessor().getIceTicks() > 0) {
            if (getData().getPotionProcessor().getSpeedPotionAmplifier() > 3) {
                this.threshold = 0;
                if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                        .getUniqueId().toString().equals(getData().getUuid().toString())) {
                    Anticheat.INSTANCE.getCheckPacketLog().add(
                            "Speed A Return Type B\n");
                }
                return true;
            }
        }

        if ((getData().getMovementProcessor().getClientWallCollision().getDelta() < 3
                && getData().getMovementProcessor().getClientWallCollision().isSet())
                && (getData().getCollisionWorldProcessor().getCollidingHorizontallyTimer().getDelta() < 3
                && getData().getCollisionWorldProcessor().getCollidingHorizontallyTimer().isSet())
                || getData().getCollisionWorldProcessor().isCollidingHorizontal()) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                    .getUniqueId().toString().equals(getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add(
                        "Speed A Return Type C\n");
            }
            return true;
        }

        if (getData().generalCancel()) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                    .getUniqueId().toString().equals(getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add(
                        "Speed A Return Type D\n");
            }
            return true;
        }

        if (getData().getGhostBlockProcessor().getLastGhostBlockTimer().hasNotPassed(0)
                && getData().getGhostBlockProcessor().getLastGhostBlockTimer().isSet()) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                    .getUniqueId().toString().equals(getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add(
                        "Speed A Return Type E\n");
            }
            return true;
        }


        if (getData().getCollisionWorldProcessor().getHalfBlockTicks() > 0
                && getData().getMovementProcessor().getDeltaY() > 0
                && (getData().getMovementProcessor().getDeltaY() % 0.015625 == 0)) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                    .getUniqueId().toString().equals(getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add(
                        "Speed A Return Type G\n");
            }
            return true;
        }


        if (!this.getData().getPotionProcessor().isSpeedPotion()
                && getData().getPotionProcessor().getSpeedPotionTicks() > 0
                || getData().getActionProcessor().getLastWalkSpeedTimer().getDelta() < 20
                && getData().getActionProcessor().getLastWalkSpeedTimer().isSet()) {
            this.threshold = 0;
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                    .getUniqueId().toString().equals(getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add(
                        "Speed A Return Type H\n");
            }
            return true;
        }

        if (this.getData().getPotionProcessor().isSpeedPotion()
                && getData().getPotionProcessor().getSpeedPotionTicks() < 1) {
            this.threshold = 0;
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                    .getUniqueId().toString().equals(getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add(
                        "Speed A Return Type I\n");
            }
            return true;
        }

        if (getData().getMovementProcessor().getLastGhostBlockAboveTick() >= 19
                && this.bypass < 10) {
            this.bypass++;
            return true;
        }

        if (getData().getGhostBlockProcessor().getLiquidBypass() > 0) {

            if ((this.waterBypassCheck += 1) < 50) {
                this.threshold = 0;
                return true;
            } else {
                if (!this.secondChance) {
                    this.waterBypassCheck /= 1.25;
                    this.secondChance = true;
                }
            }
        }

        if (data.getData() == null) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                    .getUniqueId().toString().equals(getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add(
                        "Speed A Return Type J (NULL DATA???)\n");
            }
            return true;
        }


        if ((getData().getVelocityProcessor().getServerVelocityTicks() <= 20
                || getData().getHorizontalProcessor().getVelocityTicks() < 20
                || getData().getVelocityProcessor().getVelocityTicksConfirmed() <= 20)
                && (getData().getCollisionProcessor().getWebTicks() > 0
                || getData().getBlockProcessor().getLastWebUpdateTick() < 7
                || getData().getCollisionProcessor().getWebFullTicks() > 0)) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                    .getUniqueId().toString().equals(getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add(
                        "Speed A Return Webs (Knockback inside webs)\n");
            }
            return true;
        }

        if (data.getVelocityTick() <= 20) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer()
                    .getUniqueId().toString().equals(getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add(
                        "Speed A Return Webs (Knockback 20 tick)\n");
            }
            return true;
        }

        return false;
    }
}
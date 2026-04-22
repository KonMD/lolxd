package pro.cyrent.anticheat.api.check.impl.movement.fly;

import pro.cyrent.anticheat.api.check.*;
import pro.cyrent.anticheat.impl.events.*;
import com.github.retrooper.packetevents.wrapper.play.client.*;
import pro.cyrent.anticheat.impl.processor.combat.*;
import pro.cyrent.anticheat.*;
import java.util.*;

@CheckInformation(name = "Fly", checkType = CheckType.MOVEMENT, checkNameEnum = CheckName.FLY, description = "Detects invalid vertical movements based off predictions", punishmentVL = 10.0, state = CheckState.PRE_RELEASE)
public class FlyA extends Check
{
    private double verbose;
    private boolean secondChance;
    private int delayedFlyingTicks;
    private double bypass;
    private double waterBypassCheck;
    private boolean zeroThree;
    private boolean returnNextTick;
    private boolean position;
    private boolean lastPosition;
    private boolean lastLastPosition;
    private boolean lastLastLastPosition;
    private boolean lastLastLastLastPosition;
    private boolean lastLastLastLastLastPosition;

    public FlyA() {
        this.secondChance = false;
        this.returnNextTick = false;
    }

    public void onPost(final PacketEvent event) {
        if (event.getPacketReceiveEvent() != null) {
            final WrapperPlayClientPlayerFlying flying = new WrapperPlayClientPlayerFlying(event.getPacketReceiveEvent());
            if (flying.hasPositionChanged()) {
                this.delayedFlyingTicks = 0;
            }
            this.zeroThree = false;
        }
    }

    public void onFlyCheck(final PacketEvent event) {
        if (event.isMovement()) {
            final WrapperPlayClientPlayerFlying flying = new WrapperPlayClientPlayerFlying(event.getPacketReceiveEvent());
            if (this.getData().getProtocolVersion() > 47) {
                if (!this.lastPosition || !this.lastLastPosition || !this.lastLastLastPosition || !this.lastLastLastLastPosition || !this.lastLastLastLastLastPosition || this.getData().getMovementProcessor().getDeltaXZ() < 0.12) {
                    this.zeroThree = true;
                }
            }
            else if (!this.lastPosition || !this.lastLastPosition || this.getData().getMovementProcessor().getDeltaXZ() < 0.12) {
                this.zeroThree = true;
            }
            if (this.zeroThree && this.getData().getMovementProcessor().getDeltaXZ() > 0.07 && flying.hasPositionChanged()) {
                this.zeroThree = false;
            }
            ++this.delayedFlyingTicks;
            this.lastLastLastLastLastPosition = this.lastLastLastLastPosition;
            this.lastLastLastLastPosition = this.lastLastLastPosition;
            this.lastLastLastPosition = this.lastLastPosition;
            this.lastLastPosition = this.lastPosition;
            this.lastPosition = this.position;
            this.position = flying.hasPositionChanged();
            if (!flying.hasPositionChanged()) {
                return;
            }
            final boolean clientGround = this.getData().getMovementProcessor().getTo().isOnGround();
            final boolean lastGround = this.getData().getMovementProcessor().getFrom().isOnGround();
            final double deltaY = this.getData().getMovementProcessor().getDeltaY();
            final double lastLastDeltaY = this.getData().getMovementProcessor().getLastLastDeltaY();
            double distance = Double.MAX_VALUE;
            double predicted = Double.MAX_VALUE;
            double velocityAmountY = Double.MAX_VALUE;
            boolean tookVelocity = false;
            for (final boolean slime : Arrays.asList(true, false)) {
                for (final boolean potentialFalse : Arrays.asList(true, false)) {
                    double lastDeltaY = this.getData().getMovementProcessor().getLastDeltaY();
                    if (!this.lastPosition) {
                        lastDeltaY = (lastLastDeltaY - 0.08) * 0.9800000190734863;
                        if (Math.abs(lastDeltaY) < ((this.getData().getProtocolVersion() > 47) ? 0.003 : 0.005)) {
                            lastDeltaY = 0.0;
                        }
                    }
                    double motionY = lastDeltaY - 0.08;
                    motionY *= 0.9800000190734863;
                    if (Math.abs(motionY) < ((this.getData().getProtocolVersion() > 47) ? 0.003 : 0.005)) {
                        motionY = 0.0;
                    }
                    final double jumpHeight = 0.42f + this.getData().getPotionProcessor().getJumpPotionAmplifier() * 0.1f;
                    if (!clientGround && lastGround && deltaY == jumpHeight && lastDeltaY != jumpHeight) {
                        motionY = jumpHeight;
                    }
                    final boolean canGo = (this.getData().getCollisionWorldProcessor().isSlime() || (this.getData().getCollisionWorldProcessor().isBed() && this.getData().getProtocolVersion() >= 335)) && this.getData().getMovementProcessor().getTo().isOnGround();
                    if (slime && canGo) {
                        if (this.getData().getPlayer().isSneaking()) {
                            motionY = 0.0;
                        }
                        else if (motionY < 0.0) {
                            final double fixedMotion = -motionY;
                            if (Math.abs(deltaY - fixedMotion) < 1.0E-7) {
                                motionY = fixedMotion;
                            }
                        }
                    }
                    if (!this.getData().getVelocityProcessor().getVelocityFlyQueues().isEmpty()) {
                        final VelocityProcessor.VelocityData velocityEntry = this.getData().getVelocityProcessor().getVelocityFlyQueues().pollLast();
                        if (velocityEntry != null) {
                            motionY = velocityEntry.getY();
                            tookVelocity = true;
                            velocityAmountY = velocityEntry.getY();
                        }
                    }
                    if (potentialFalse && this.getData().getCollisionWorldProcessor().getBlockAboveTimer().getDelta() < 4 && this.getData().getCollisionWorldProcessor().getBlockAboveTimer().isSet() && deltaY != lastDeltaY) {
                        motionY = -0.0784000015258789;
                    }
                    final double current = Math.abs(motionY - deltaY);
                    if (current < distance) {
                        predicted = motionY;
                        distance = current;
                    }
                }
            }
            final double deltaXZ = this.getData().getMovementProcessor().getDeltaXZ();
            final boolean bouncyFix = (this.getData().getCollisionWorldProcessor().getSlimeTicks() > 0 || this.getData().getCollisionWorldProcessor().isBed()) && (this.zeroThree || this.delayedFlyingTicks > 0 || deltaXZ < 0.2);
            final boolean fixSkullAbove = this.getData().getCollisionWorldProcessor().isBlockAbove() && this.getData().getCollisionWorldProcessor().isSkull();
            final boolean fixGay = (this.getData().getCollisionWorldProcessor().isSnowHasIncompleteLayer() || (this.getData().getCollisionWorldProcessor().getHalfBlockTimer().getDelta() < 12 && this.getData().getCollisionWorldProcessor().getHalfBlockTimer().isSet())) && this.getData().getCollisionWorldProcessor().getBlockAboveTimer().getDelta() < 7 && this.getData().getCollisionWorldProcessor().getBlockAboveTimer().isSet();
            final int max = 20 + this.getData().getTransactionProcessor().getPingTicks();
            final boolean noMoveLag = this.getData().getMovementProcessor().getDeltaXZ() == 0.0 && this.zeroThree && deltaY == 0.0 && (this.getData().getActionProcessor().getTeleportTicks() < max || this.getData().getLastTeleport().getDelta() < max || this.getData().getLastWorldChange().getDelta() < max || this.getData().getTransactionProcessor().getTransactionQueue().size() > 20 || this.getData().getTransactionProcessor().getTransactionPing() > 200L || this.getData().getTransactionProcessor().getTransactionPing() < 20L);
            final boolean tp = (this.getData().getActionProcessor().getTeleportTicks() < 3 || this.getData().getActionProcessor().isTeleportingReal()) && this.getData().getCollisionWorldProcessor().isGround() && (this.getData().getMovementProcessor().getDeltaXZ() == 0.0 || this.getData().getMovementProcessor().getLastDeltaXZ() == 0.0);
            final boolean negativeVelocityAutism = tookVelocity && velocityAmountY < -0.06 && velocityAmountY > -0.08;
            final double threshold = fixGay ? 0.2 : ((bouncyFix || fixSkullAbove) ? 0.12 : (((this.zeroThree && this.getData().getProtocolVersion() > 47 && deltaY < -0.07 && deltaY > -0.08 && predicted > 0.003 && predicted < 0.003017) || tp) ? 0.08 : (noMoveLag ? 0.08 : ((this.getData().getCollisionWorldProcessor().getBlockAboveTimer().getDelta() < 3) ? 0.06 : ((this.zeroThree && this.getData().getProtocolVersion() > 47) ? (0.06 * ((this.delayedFlyingTicks == 0) ? 1 : this.delayedFlyingTicks)) : ((this.zeroThree && (this.getData().getCollisionProcessor().isServerGround() || this.getData().getCollisionProcessor().isLastServerGround()) && deltaY < 0.0 && deltaY > -0.155 && predicted < 0.0 && deltaXZ <= 0.03) ? 0.155 : (this.zeroThree ? 0.074 : 1.0E-6)))))));
            final boolean invalid = distance != Double.MAX_VALUE && predicted != Double.MAX_VALUE && distance > threshold && !clientGround && !lastGround && !this.getData().getCollisionWorldProcessor().isGround();
            if (this.returnNextTick) {
                this.returnNextTick = false;
                if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                    Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 14 (Return Next Tick)\n");
                }
                return;
            }
            if (!this.exempt(deltaY, negativeVelocityAutism) && invalid) {
                this.getData().getSetBackProcessor().setLastInvalidTick(50.0);
                if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                    Anticheat.INSTANCE.getCheckPacketLog().add("Fly A is currently failing, last threshold: " + this.verbose + "\n");
                }
                final double verbose = this.verbose + 1.0;
                this.verbose = verbose;
                if (verbose > 2.75) {
                    if (this.getData().getMovementProcessor().isLastHeldItemExempt()) {
                        if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                            Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 15 (SetBack for cancel place)\n");
                        }
                        this.fail("Invalid vertical prediction", "offset=" + distance, "max-offset=" + threshold, "zeroZeroThree=" + this.zeroThree, "deltaY=" + deltaY, "predicted=" + predicted, "deltaXZ=" + deltaXZ, "lastOnSlimeTime=" + this.getData().getCollisionWorldProcessor().getSlimeTicks());
                    }
                }
                else {
                    this.verbose -= Math.min(this.verbose, this.zeroThree ? 0.03 : 0.01);
                }
            }
        }
    }

    private boolean exempt(final double deltaY, final boolean negativeVelocity) {
        final double motion = -0.09800000190734864;
        if (Math.abs(deltaY - motion) < 1.0E-7) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 0 | Invalid Chunk Motion");
            }
            return true;
        }
        if (negativeVelocity && Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
            Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 0.5 | Negative Velocity");
        }
        if ((this.getData().getActionProcessor().getLastVehicleTimer().hasNotPassed(3) && this.getData().getActionProcessor().getLastVehicleTimer().isSet()) || this.getData().getCollisionWorldProcessor().getClimbableTicks() > 0 || this.getData().getHorizontalProcessor().getLastSetBackTimer().getDelta() < 5 || this.getData().getCollisionWorldProcessor().getPistionTicks() > 0 || (this.getData().getMovementProcessor().getLastFlightTimer().getDelta() < 40 && this.getData().getMovementProcessor().getLastFlightTimer().isSet()) || this.getData().getCollisionProcessor().getWebTicks() > 0 || this.getData().getPistonUpdateTimer().getDelta() < 3 || this.getData().isBedrock() || this.getData().getLastWorldChange().getDelta() < 20 || this.getData().getCollisionWorldProcessor().isSnowHasIncompleteLayer() || (this.getData().getPotionProcessor().isJumpPotion() && this.getData().getPotionProcessor().getJumpPotionTicks() < 1) || (!this.getData().getPotionProcessor().isJumpPotion() && this.getData().getPotionProcessor().getJumpPotionTicks() > 0) || this.getData().getCollisionProcessor().getLiquidFullyTicks() > 0 || this.getData().getCollisionProcessor().getLastEnderDragonNearTimer().hasNotPassed(20) || this.getData().getVelocityProcessor().getExtraVelocityTicks() < 7 || this.getData().getMovementProcessor().getTo() == null || this.getData().getCollisionProcessor().getNearBoatTicks() > 0 || this.getData().getPotionProcessor().getJumpPotionAmplifier() > 90) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 1\nvehicle=" + this.getData().getActionProcessor().getLastVehicleTimer().hasNotPassed(9) + "\nClimbing=" + (this.getData().getCollisionWorldProcessor().getClimbableTicks() > 0) + "\nPiston=" + (this.getData().getCollisionWorldProcessor().getPistionTicks() > 0) + "\nFlight=" + (this.getData().getMovementProcessor().getLastFlightTimer().getDelta() < 40) + "\nWeb=" + (this.getData().getCollisionProcessor().getWebTicks() > 0) + "\nPiston=" + (this.getData().getPistonUpdateTimer().getDelta() < 3) + "\nBedrock-User=" + this.getData().isBedrock() + "\nWorldChange=" + (this.getData().getLastWorldChange().getDelta() < 20) + "\nSnow=" + this.getData().getCollisionWorldProcessor().isSnowHasIncompleteLayer() + "\nJumpFix-A=" + (this.getData().getPotionProcessor().isJumpPotion() && this.getData().getPotionProcessor().getJumpPotionTicks() < 1) + "\nJumpFix-B=" + (!this.getData().getPotionProcessor().isJumpPotion() && this.getData().getPotionProcessor().getJumpPotionTicks() > 0) + "\nLiquid=" + (this.getData().getCollisionProcessor().getLiquidFullyTicks() > 0) + "\nDragon=" + this.getData().getCollisionProcessor().getLastEnderDragonNearTimer().hasNotPassed(20) + "\nJumpAmp=" + this.getData().getPotionProcessor().getJumpPotionAmplifier() + "\nNearBoat=" + (this.getData().getCollisionProcessor().getNearBoatTicks() > 0) + "\nNull Location=" + (this.getData().getMovementProcessor().getTo() == null) + "\n");
            }
            return true;
        }
        if (this.getData().generalCancel()) {
            this.verbose = 0.0;
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 2 (General Cancel)\n");
            }
            return true;
        }
        if ((this.getData().getCollisionWorldProcessor().isHalfBlock() || this.getData().getCollisionWorldProcessor().getWallTicks() > 0) && this.getData().getMovementProcessor().isPositionGround()) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 3 (Half Block Position Ground)\n");
            }
            return true;
        }
        if (this.getData().getMovementProcessor().getComboModeTicks() > 0) {
            this.verbose -= Math.min(this.verbose, 0.075);
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 3.5 (Combo Mode Exempt)\n");
            }
            return true;
        }
        if (this.getData().getGhostBlockProcessor().getLastInvalidTick() < 5) {
            this.verbose = 0.0;
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 4 (Invalid Ghost Block Tick)\n");
            }
            return true;
        }
        if (this.getData().getGhostBlockProcessor().getLastGhostBlockTimer().getDelta() < 3 && this.getData().getGhostBlockProcessor().getLastGhostBlockTimer().isSet()) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 5 (Ghost Block)\n");
            }
            return true;
        }
        final double toY = this.getData().getMovementProcessor().getTo().getPosY();
        final double fromY = this.getData().getMovementProcessor().getFrom().getPosY();
        final double deltaXZ = this.getData().getMovementProcessor().getDeltaXZ();
        if (fromY > toY && deltaXZ < 0.125 && this.getData().getPotionProcessor().getJumpPotionTicks() > 0) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 6 (Low DeltaXZ & Jump Potion While Moving Down)\n");
            }
            return true;
        }
        if (this.getData().getActionProcessor().isTeleportingV3() && this.getData().getCollisionWorldProcessor().getAnvilTicks() > 0) {
            this.verbose = 0.0;
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 7 (Anvil Teleport)\n");
            }
            return true;
        }
        if (this.getData().getCollisionProcessor().isWebFullCheck() || (this.getData().getActionProcessor().getRespawnTimer().getDelta() < 10 && this.getData().getActionProcessor().getRespawnTimer().isSet()) || this.getData().getTeleportProcessor().isPossiblyTeleporting() || (this.getData().getHorizontalProcessor().getLastSetBackTimer().getDelta() < 10 && this.getData().getHorizontalProcessor().getLastSetBackTimer().isSet()) || (this.getData().getLastMovementCancelTimer().getDelta() < 5 && this.getData().getLastMovementCancelTimer().isSet()) || this.getData().getCollisionProcessor().isWebInside()) {
            this.returnNextTick = true;
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 8 (Web/teleport/movement cancel): , setback=" + (this.getData().getHorizontalProcessor().getLastSetBackTimer().getDelta() < 10) + ", teleporting=" + this.getData().getTeleportProcessor().isPossiblyTeleporting() + ", exploding=" + (this.getData().getActionProcessor().getExplosionTimer().getDelta() < 10) + ", cancel=" + (this.getData().getLastMovementCancelTimer().getDelta() < 5) + ", webInside=" + this.getData().getCollisionProcessor().isWebInside() + ", webFullInside=" + this.getData().getCollisionProcessor().isWebFullCheck() + "\n");
            }
            return true;
        }
        if (this.getData().getMovementProcessor().getLastGhostBlockAboveTick() >= 19) {
            final double bypass = this.bypass + 1.0;
            this.bypass = bypass;
            if (bypass < 20.0) {
                this.verbose = 0.0;
                if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                    Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 9 (Ghost Above Block Bypass)\n");
                }
                return true;
            }
        }
        if (this.getData().getLastRotate() > 0) {
            this.getData().setLastRotate(this.getData().getLastRotate() - 1);
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 21 (Rotate Simulator)\n");
            }
            return true;
        }
        if (this.getData().getHorizontalProcessor().getVelocitySimulator().getLastVelocitySimulatedTimer().getDelta() < 3 && this.getData().getHorizontalProcessor().getVelocitySimulator().getLastVelocitySimulatedTimer().isSet()) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 20 (Velocity Simulator)\n");
            }
            return true;
        }
        if (this.getData().getGhostBlockProcessor().getLiquidBypass() > 0) {
            final double waterBypassCheck = this.waterBypassCheck + 1.0;
            this.waterBypassCheck = waterBypassCheck;
            if (waterBypassCheck < 10.0) {
                this.verbose = 0.0;
                if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                    Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 10 (Liquid Bypass)\n");
                }
                return true;
            }
            if (!this.secondChance) {
                this.waterBypassCheck /= 1.25;
                this.secondChance = true;
            }
        }
        final boolean thresholdFix = deltaY < 0.0 && deltaXZ < 0.2 && (this.getData().getVelocityProcessor().getServerVelocityTicks() <= 20 || this.getData().getVelocityProcessor().getVelocityTicksConfirmed() <= 20);
        final boolean collisionVelFix = (this.getData().getVelocityProcessor().getServerVelocityTicks() <= 10 || this.getData().getVelocityProcessor().getVelocityTicksConfirmed() <= 10) && ((this.getData().getCollisionWorldProcessor().getCollidingHorizontallyTimer().getDelta() < 3 && this.getData().getCollisionWorldProcessor().getCollidingHorizontallyTimer().isSet()) || (this.getData().getMovementProcessor().getClientWallCollision().getDelta() < 3 && this.getData().getMovementProcessor().getClientWallCollision().isSet()));
        if (collisionVelFix) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 11 (Collision Velocity Fix)\n");
            }
            return true;
        }
        if (thresholdFix && this.getData().getCollisionWorldProcessor().getBlockAboveTimer().getDelta() < 10 && this.getData().getCollisionWorldProcessor().getBlockAboveTimer().isSet()) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 12 (Block Above Threshold Fix)\n");
            }
            return true;
        }
        if (this.getData().getCollisionWorldProcessor().getBlockAboveTicks() > 0 && this.getData().getPotionProcessor().getJumpPotionTicks() > 0) {
            this.verbose -= Math.min(this.verbose, this.zeroThree ? 0.03 : 0.01);
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 13 (Block Above & Jump Potion)\n");
            }
            return true;
        }
        if (this.getData().getCollisionWorldProcessor().getHalfBlockTicks() > 0 && (this.getData().getCollisionWorldProcessor().isGround() || this.getData().getCollisionProcessor().isServerGround()) && ((this.getData().getCollisionWorldProcessor().getHalfBlockTimer().getDelta() < 10 && this.getData().getCollisionWorldProcessor().getHalfBlockTimer().isSet()) || (this.getData().getCollisionWorldProcessor().getBlockAboveTimer().getDelta() < 20 && this.getData().getCollisionWorldProcessor().getBlockAboveTimer().isSet()))) {
            if (Anticheat.INSTANCE.getPacketLogPlayer() != null && Anticheat.INSTANCE.getPacketLogPlayer().getUniqueId().toString().equals(this.getData().getUuid().toString())) {
                Anticheat.INSTANCE.getCheckPacketLog().add("Fly A Return Type 14 (Block Above & Half Block)\n");
            }
            return true;
        }
        return false;
    }
}

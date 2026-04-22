package pro.cyrent.anticheat.api.check.impl.misc.timer;

import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import pro.cyrent.anticheat.api.check.*;
import pro.cyrent.anticheat.impl.events.PacketEvent;
import pro.cyrent.anticheat.impl.processor.connection.TransactionProcessor;

import java.util.concurrent.TimeUnit;

@CheckInformation(
        name = "Timer",
        checkType = CheckType.MISC,
        checkNameEnum = CheckName.TIMER,
        description = "Detects illegal timer speed changes",
        state = CheckState.RELEASE)
public class TimerA extends Check {

    private static final double MIN_TIMER_SPEED = 0.6; // prevent tiny spurious timer speeds under load
    private static final int BUFFER_THRESHOLD = 6; // increase threshold to avoid false positives with many players

    private final long addBalance = TimeUnit.MILLISECONDS.toNanos(50L);

    public long timerDClockMovement = (long) (System.nanoTime() - 6e10);
    public boolean movement;
    public long timerDBalance;
    public long lol;

    private long lastSex = System.currentTimeMillis();
    private long sex = -50;

    private double bufferFLying;
    private double bufferTransaction;
    private double negativeTimerBuffer;
    private double lastTimerSpeed = 1.0;
    private int lastServerFail;
    private boolean waitingTeleport;

    /**
     * I want extra food money for this ;)
     */

    @Override
    public void onPacket(PacketEvent event) {

        if (event.getPacketSendEvent() != null) {
            if (event.isServerConfirmation()) {
                this.lastServerFail++;
            }

            if (event.getPacketSendEvent().getPacketType() == PacketType.Play.Server.PLAYER_POSITION_AND_LOOK) {
                this.timerDBalance -= this.addBalance;
                this.sex -= 50L;
                this.waitingTeleport = true;
            }
        }

        if (event.getPacketReceiveEvent() != null) {
            if (event.isMovement()) {
                WrapperPlayClientPlayerFlying flying = new WrapperPlayClientPlayerFlying(event.getPacketReceiveEvent());

                if (flying.hasRotationChanged() && flying.hasPositionChanged()) {
                    this.waitingTeleport = false;
                }

                this.preHandleTransaction(event);
                this.preHandleFLying(event);
            }
        }
    }

    private void preHandleFLying(PacketEvent event) {
        long delta = event.getTimestamp() - this.lastSex;
        this.lastSex = event.getTimestamp();

        if (this.lastSex != -1L) {
            this.sex += 50L;
            this.sex -= delta;

            if (this.getData().getMovementProcessor().getTick() > 20) {
                this.handlePostSex();
            }
        }
    }

    private void handlePostSex() {

        if (this.sex > 50L && !this.waitingTeleport) {

            if (getData().getLastTeleport().isSet()
                    && getData().getLastTeleport().getDelta() < 10
                    || exempt()
                    || (getData().getHorizontalProcessor().getVelocitySimulator()
                    .getLastVelocitySimulatedTimer().isSet()
                    && getData().getHorizontalProcessor().getVelocitySimulator()
                    .getLastVelocitySimulatedTimer().getDelta() < 7)) {
                this.sex = 0L;
                return;
            }

            if (this.lastServerFail < 1200) {

                if (!this.exempt() && this.bufferFLying++ > BUFFER_THRESHOLD) {

                    // this will cause a disabler but whatever
                    long txPing = getData().getTransactionProcessor().getTransactionPing();
                    long keepAlivePing = getData().getTransactionProcessor().getKeepAlivePing();
                    long postTx = getData().getTransactionProcessor().getPostTransactionPing();

                    if (txPing > 800
                            || txPing == 0
                            || keepAlivePing == 0
                            || postTx > 800
                            || keepAlivePing > 800) {
                        getData().setBack();
                        getData().sendDevAlert("Timer A", "High ping while flagging",
                                "transaction-ping="+txPing,
                                "transaction-ping-post="+postTx,
                                "keep-alive="+keepAlivePing);
                        this.bufferFLying = 2;

                        return;
                    }


                    this.bufferFLying = 3;

                    this.fail("real-balance=" + this.sex,
                            "flying-balance=" + this.timerDBalance,
                            "lastFail=" + this.lastServerFail,
                            "lol=" + this.lol,
                            "bufferFly=" + this.bufferFLying,
                            "bufferTrans=" + this.bufferTransaction,
                            "movement=" + this.movement);
                }
            }

            this.sex = 0L;
        } else if (this.sex < -150L && !this.waitingTeleport) {

            if (getData().getLastTeleport().isSet()
                    && getData().getLastTeleport().getDelta() < 10
                    || exempt()
                    || (getData().getHorizontalProcessor().getVelocitySimulator()
                    .getLastVelocitySimulatedTimer().isSet()
                    && getData().getHorizontalProcessor().getVelocitySimulator().getLastVelocitySimulatedTimer().getDelta() < 7)) {
                this.sex = 0L;
                return;
            }

            if (this.lastServerFail < 1200
                    && this.lastTimerSpeed < 0.85
                    && getData().getMovementProcessor().getTick() > 60) {

                boolean highPing = getData().getTransactionProcessor().getTransactionPing() > 800
                        || getData().getTransactionProcessor().getTransactionPing() == 0
                        || getData().getTransactionProcessor().getKeepAlivePing() == 0
                        || getData().getTransactionProcessor().getPostTransactionPing() > 800
                        || getData().getTransactionProcessor().getKeepAlivePing() > 800;

                if (highPing) {
                    this.negativeTimerBuffer = Math.max(0, this.negativeTimerBuffer - 0.25);
                    this.sex = 0L;
                    return;
                }

                if (!this.exempt() && ++this.negativeTimerBuffer > BUFFER_THRESHOLD) {
                    this.fail("real-balance=" + this.sex,
                            "type=negative",
                            "timerSpeed=" + this.lastTimerSpeed,
                            "lastFail=" + this.lastServerFail,
                            "bufferNeg=" + this.negativeTimerBuffer,
                            "bufferTrans=" + this.bufferTransaction,
                            "movement=" + this.movement);
                    this.negativeTimerBuffer = 3;
                }
            } else {
                this.negativeTimerBuffer -= this.negativeTimerBuffer > 0 ? 0.05 : 0;
            }

            this.sex = 0L;
        } else {
            this.bufferFLying -= this.bufferFLying > 0 ? 0.001 : 0;
            this.negativeTimerBuffer -= this.negativeTimerBuffer > 0 ? 0.05 : 0;
        }
    }

    private void postHandleTransaction(double timerSpeed) {

        if (getData().getLastTeleport().isSet()
                && getData().getLastTeleport().getDelta() < 3
                || (getData().getHorizontalProcessor().getVelocitySimulator()
                .getLastVelocitySimulatedTimer().isSet()
                && getData().getHorizontalProcessor().getVelocitySimulator().getLastVelocitySimulatedTimer().getDelta() < 7)) {
            this.timerDBalance -= this.addBalance;
            return;
        }

        if (this.timerDBalance > System.nanoTime() && timerSpeed >= 1.0 && !exempt()
                && getData().getMovementProcessor().getTick() > 20) {
            this.timerDBalance -= this.addBalance;

            if (!this.waitingTeleport && this.bufferTransaction++ > BUFFER_THRESHOLD) {
                this.bufferTransaction = 3;

                if (this.sex < -500L) {
                    this.sex = -350L;
                }

                this.lastServerFail = 0;
            }
        } else {
            this.bufferTransaction -= this.bufferTransaction > 0 ? 0.001 : 0;
        }
    }

    private boolean exempt() {
        return getData().generalCancel();
    }

    private void preHandleTransaction(PacketEvent event) {
        this.timerDBalance += this.addBalance;

        long lastPacket = event.getTimestamp() - this.lol;
        this.lol = event.getTimestamp();

        double rawTimerSpeed = Math.min(50D / (lastPacket < 1 ? 20L : lastPacket), 20D);
        double timerSpeed = Math.max(MIN_TIMER_SPEED, rawTimerSpeed); // clamp to avoid spurious tiny speeds under load
        this.lastTimerSpeed = timerSpeed;

        this.postHandleTransaction(timerSpeed);
        this.timerDBalance = Math.max(this.timerDBalance, this.timerDClockMovement - ((long) 120e6));
        this.movement = true;
    }

    public void handleTransaction(TransactionProcessor.TimerTransactionEntry entry) {

        if (entry == null) {
            return;
        }

        if (this.movement) {
            this.timerDClockMovement = entry.getNanotime();
            //getData().getProcessorManager().getTransactionProcessor().getLastPlayerClock();
            this.movement = false;
        }
    }
}
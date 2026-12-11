package org.firstinspires.ftc.teamcode.pedro.Rev_V6.subsystems;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.pedro.Rev_V6.config.V6Settings;

/** CR feeder with a nonblocking, optional RPM interlock. */
public final class FeederSubsystem {
    public enum State {
        OFF("Off"), WAIT_RPM("Waiting for RPM"), FORWARD("Feeding"),
        PAUSED("Recovering RPM"), REVERSE("Reversing feeder");

        public final String display;
        State(String display) { this.display = display; }
    }

    private final CRServo servo;
    private State state = State.OFF;
    private boolean forwardRequested;
    private boolean reverseRequested;
    private boolean waitForRpm;
    private boolean recover;
    private long recoveredAt = -1;
    private long stateSince = System.nanoTime();
    private long forwardNanos;

    public FeederSubsystem(HardwareMap hardwareMap) {
        servo = hardwareMap.get(CRServo.class, V6Settings.Hardware.FEEDER);
        servo.setPower(0);
    }

    public void requestForward(boolean requested, boolean recoverBetweenShots) {
        if (!requested) {
            if (forwardRequested) stop();
            return;
        }
        request(V6Settings.Shooter.RPM_INTERLOCK_ENABLED, recoverBetweenShots);
    }

    /** Timed Autos supply their own readiness policy. */
    public void request(boolean requireRpm, boolean recoverBetweenShots) {
        if (reverseRequested) stop();
        forwardRequested = true;
        waitForRpm = requireRpm;
        recover = requireRpm && recoverBetweenShots;
    }

    public void request() {
        request(V6Settings.Shooter.RPM_INTERLOCK_ENABLED, V6Settings.Shooter.RECOVERY_ENABLED);
    }

    public void reverseHeld(boolean held) {
        if (held && !reverseRequested) {
            stop();
            reverseRequested = true;
        } else if (!held && reverseRequested) {
            stop();
        }
    }

    public void stop() {
        forwardRequested = false;
        reverseRequested = false;
        recoveredAt = -1;
        output(State.OFF, 0, System.nanoTime());
    }

    public State state() { return state; }

    public double forwardSeconds() {
        long elapsed = state == State.FORWARD ? System.nanoTime() - stateSince : 0;
        return (forwardNanos + elapsed) / 1e9;
    }

    public void resetFeedTime() {
        forwardNanos = 0;
        stateSince = System.nanoTime();
    }

    public void update(ShooterSubsystem shooter) {
        long now = System.nanoTime();
        if (reverseRequested) {
            output(State.REVERSE, V6Settings.Feeder.REVERSE_POWER, now);
        } else if (forwardRequested) {
            if (shooter == null || !shooter.enabled()) {
                // Disabled interlock still requires a shooter command for forward feed.
                stop();
            } else if (waitForRpm && !shooter.reachedInitialSpeed()) {
                output(State.WAIT_RPM, 0, now);
            } else if (recover && waitingForRecovery(shooter, now)) {
                output(State.PAUSED, 0, now);
            } else {
                output(State.FORWARD, V6Settings.Feeder.POWER, now);
            }
        }
    }

    private boolean waitingForRecovery(ShooterSubsystem shooter, long now) {
        if (state != State.PAUSED) {
            // A lower shot preset must still be able to recover to its own target.
            return state == State.FORWARD
                    && shooter.actual() < Math.min(shooter.target(), V6Settings.Shooter.ACTIVE_MIN_RPM);
        }
        if (shooter.actual() < Math.min(shooter.target(), V6Settings.Shooter.RECOVER_RPM)) {
            recoveredAt = -1;
            return true;
        }
        if (recoveredAt < 0) recoveredAt = now;
        if ((now - recoveredAt) / 1_000_000L < V6Settings.Shooter.RECOVER_STABLE_MS) return true;
        recoveredAt = -1;
        return false;
    }

    private void output(State next, double power, long now) {
        if (state == State.FORWARD) forwardNanos += now - stateSince;
        state = next;
        stateSince = now;
        servo.setPower(power);
    }
}

package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.subsystems;

import com.qualcomm.robotcore.hardware.*;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;

/** Single 5203 6000-RPM 1:1 flywheel. Hub velocity PIDF owns the feedback loop. */
public final class ShooterSubsystem {
    private final DcMotorEx motor;
    private V6Settings.Preset preset = V6Settings.Preset.NORMAL;
    private boolean enabled, ready, readyEvent, rumbleArmed = true;

    /** Jam clear bypasses normal velocity PIDF and applies bounded reverse power. */
    private boolean jamClearRequested, jamClearReversing;

    private long stableSince = -1;
    private double target, actual, offset;
    private boolean initialReady;
    private double p = V6Settings.Shooter.P;
    private double d = V6Settings.Shooter.D;
    private final double i = V6Settings.Shooter.I;
    private final double nominalF = V6Settings.Shooter.F;
    private double toleranceRpm = V6Settings.Shooter.READY_TOL_RPM;
    private long stableMs = V6Settings.Shooter.READY_STABLE_MS;
    private double appliedP = Double.NaN, appliedD, appliedF;
    private Double testTargetRpm;

    public ShooterSubsystem(HardwareMap h) {
        motor = h.get(DcMotorEx.class, V6Settings.Hardware.SHOOTER);
        motor.setDirection(
                V6Settings.Shooter.REVERSED
                        ? DcMotorSimple.Direction.REVERSE
                        : DcMotorSimple.Direction.FORWARD);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor.setVelocity(0);
    }

    public void enable(boolean on) {
        if (jamClearRequested) jamClearHeld(false);
        if (enabled == on) return;
        rumbleArmed = on;
        enabled = on;
        reset();
        if (!on) {
            target = 0;
            motor.setVelocity(0);
        }
    }

    public void enable() {
        enable(true);
    }

    public void disable() {
        enable(false);
    }

    public void toggle() {
        enable(!enabled);
    }

    public boolean enabled() {
        return enabled;
    }

    private double baseline() {
        if (testTargetRpm != null) return testTargetRpm;
        return preset == V6Settings.Preset.CLOSE
                ? V6Settings.Shooter.CLOSE_RPM
                : preset == V6Settings.Preset.ANGLED
                        ? V6Settings.Shooter.ANGLED_RPM
                        : V6Settings.Shooter.NORMAL_RPM;
    }

    public void preset(V6Settings.Preset p) {
        preset = p;
        testTargetRpm = null;
        offset = 0;
        rumbleArmed = true;
        reset();
    }

    public V6Settings.Preset preset() {
        return preset;
    }

    public void cycle() {
        preset(
                preset == V6Settings.Preset.NORMAL
                        ? V6Settings.Preset.CLOSE
                        : preset == V6Settings.Preset.CLOSE
                                ? V6Settings.Preset.ANGLED
                                : V6Settings.Preset.NORMAL);
    }

    public void adjust(double delta) {
        double nextOffset =
                Math.max(0, Math.min(V6Settings.Shooter.MAX_RPM, baseline() + offset + delta))
                        - baseline();
        if (nextOffset != offset) {
            offset = nextOffset;
            reset();
        }
    }

    public void resetAdjust() {
        if (offset != 0) {
            offset = 0;
            reset();
        }
    }

    public double offset() {
        return offset;
    }

    public void setTestTuning(double rpm, double newP, double newD, double tolerance, long timeMs) {
        testTargetRpm = rpm;
        offset = 0;
        p = newP;
        d = newD;
        toleranceRpm = tolerance;
        stableMs = timeMs;
        rumbleArmed = true;
        reset();
    }

    public void applyTestGains(double testP, double testD, double testRpm, double tolRpm, long readyMs) {
        setTestTuning(testRpm, testP, testD, tolRpm, readyMs);
    }

    public void jamClearHeld(boolean held) {
        if (!held) {
            if (jamClearRequested) {
                motor.setPower(0);
                if (jamClearReversing) {
                    motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                    appliedP = Double.NaN;
                }
                motor.setVelocity(0);
            }
            jamClearRequested = false;
            jamClearReversing = false;
            return;
        }

        if (!jamClearRequested) {
            enabled = false;
            target = 0;
            reset();
            motor.setVelocity(0);
            jamClearRequested = true;
            jamClearReversing = false;
        }
    }

    public void setJamClearRequested(boolean requested) {
        jamClearHeld(requested);
    }

    public boolean isJamClearRequested() {
        return jamClearRequested;
    }

    public boolean jamClearing() {
        return jamClearRequested;
    }

    public boolean reversing() {
        return jamClearReversing;
    }

    public void reset() {
        ready = false;
        readyEvent = false;
        initialReady = false;
        stableSince = -1;
    }

    public boolean ready() {
        return ready;
    }

    public boolean reachedInitialSpeed() {
        return initialReady;
    }

    public boolean consumeReadyEvent() {
        boolean e = readyEvent;
        readyEvent = false;
        return e;
    }

    public boolean pollReadyEvent() {
        return consumeReadyEvent();
    }

    public double target() {
        return target;
    }

    public double actual() {
        return actual;
    }

    public void update(double volts) {
        if (jamClearRequested) {
            double signedRpm =
                    motor.getVelocity()
                            * 60.0
                            / V6Settings.Shooter.TICKS_PER_REV
                            / V6Settings.Shooter.GEAR_RATIO;
            actual = Math.abs(signedRpm);
            target = 0;

            // Coast down first: never command reverse into a spinning flywheel.
            if (!jamClearReversing) {
                motor.setVelocity(0);
                if (actual <= V6Settings.JamClear.START_MAX_ABS_RPM) {
                    motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                    jamClearReversing = true;
                }
            }

            if (jamClearReversing) {
                double maxPower =
                        Math.max(
                                0,
                                Math.min(
                                        1.0,
                                        V6Settings.JamClear.SHOOTER_MAX_REVERSE_POWER));
                double targetRpm = -Math.abs(V6Settings.JamClear.SHOOTER_REVERSE_RPM);
                double error = targetRpm - signedRpm;
                // Nonpositive power only: never drive forward during jam clear.
                double power =
                        Math.max(
                                -maxPower,
                                Math.min(0, error * V6Settings.JamClear.SHOOTER_REVERSE_KP));
                motor.setPower(power);
            }
            return;
        }
        target =
                enabled
                        ? Math.max(0, Math.min(V6Settings.Shooter.MAX_RPM, baseline() + offset))
                        : 0;
        double scale =
                V6Settings.Shooter.VOLTAGE_F_COMP && volts > 1
                        ? Math.max(
                                1 / V6Settings.Shooter.MAX_F_SCALE,
                                Math.min(
                                        V6Settings.Shooter.MAX_F_SCALE,
                                        V6Settings.Shooter.NOMINAL_VOLTS / volts))
                        : 1;
        double f = nominalF * scale;
        if (appliedP != p || appliedD != d || Math.abs(appliedF - f) > .02) {
            motor.setPIDFCoefficients(
                    DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(p, i, d, f));
            appliedP = p;
            appliedD = d;
            appliedF = f;
        }
        motor.setVelocity(
                target
                        * V6Settings.Shooter.TICKS_PER_REV
                        * V6Settings.Shooter.GEAR_RATIO
                        / 60.0);
        actual =
                Math.abs(motor.getVelocity())
                        * 60.0
                        / V6Settings.Shooter.TICKS_PER_REV
                        / V6Settings.Shooter.GEAR_RATIO;
        if (!enabled || target <= 0 || Math.abs(actual - target) > toleranceRpm) {
            ready = false;
            stableSince = -1;
            return;
        }
        long now = System.nanoTime();
        if (stableSince < 0) stableSince = now;
        if ((now - stableSince) / 1_000_000L < stableMs) return;
        if (!ready) {
            ready = true;
            initialReady = true;
            if (rumbleArmed) {
                readyEvent = true;
                rumbleArmed = false;
            }
        }
    }

    public void stop() {
        disable();
        motor.setVelocity(0);
    }
}

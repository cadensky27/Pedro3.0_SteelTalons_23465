package org.firstinspires.ftc.teamcode.pedro.Rev_V6.subsystems;

import com.qualcomm.robotcore.hardware.*;

import org.firstinspires.ftc.teamcode.pedro.Rev_V6.config.V6Settings;

/** Single 5203 6000-RPM 1:1 flywheel. Hub velocity PIDF owns the feedback loop. */
public final class ShooterSubsystem {
    private final DcMotorEx motor;
    private V6Settings.Preset preset = V6Settings.Preset.NORMAL;
    private boolean enabled, ready, readyEvent, rumbleArmed = true;

    /** Jam clear bypasses normal velocity PIDF and applies bounded reverse power. */

    private long stableSince = -1;
    private double target, actual, offset;
    // Latches the first stable spin-up so the feeder can apply its own between-shot recovery rules.
    private boolean initialReady;
    private double p = V6Settings.Shooter.P;
    private double d = V6Settings.Shooter.D;
    private final double i = V6Settings.Shooter.I;
    private final double nominalF = V6Settings.Shooter.F;
    private double toleranceRpm = V6Settings.Shooter.READY_TOL_RPM;
    private long stableMs = V6Settings.Shooter.READY_STABLE_MS;
    private double appliedP = Double.NaN, appliedD, appliedF;
    // Pit tuning is session-only. Presets and trim remain the competition defaults.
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
        // Normal shooting and reverse clearing must never command the motor together.
        if (enabled == on) return;
        rumbleArmed = on;
        enabled = on;
        reset();
        if (!on) {
            target = 0;
            motor.setVelocity(0);
        }
    }

    public void toggle() {
        enable(!enabled);
    }

    public boolean enabled() {
        return enabled;
    }

    private void reset() {
        ready = false;
        initialReady = false;
        readyEvent = false;
        stableSince = -1;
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

    /** Changes apply only to this instance of the shooter in the pit tuner. */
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

    /** Latched until shooter shutdown, reversal, or target/tuning change. */
    public boolean reachedInitialSpeed() {
        return initialReady;
    }

    // Refresh measured RPM/readiness without blocking driving or other mechanisms.
    public void update(double volts) {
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
                target * V6Settings.Shooter.TICKS_PER_REV * V6Settings.Shooter.GEAR_RATIO / 60.0);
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
        long now = System.nanoTime() / 1000000;
        if (stableSince < 0) stableSince = now;
        if (!ready && now - stableSince >= stableMs) {
            ready = true;
            initialReady = true;
            if (rumbleArmed) {
                readyEvent = true;
                rumbleArmed = false;
            }
        }
    }

    public boolean consumeReadyEvent() {
        boolean e = readyEvent;
        readyEvent = false;
        return e;
    }

    public boolean ready() {
        return ready;
    }

    public double target() {
        return target;
    }

    public double actual() {
        return actual;
    }
}

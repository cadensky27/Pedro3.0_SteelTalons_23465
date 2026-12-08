package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.tools;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.subsystems.FeederSubsystem;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.subsystems.ShooterGateSubsystem;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.subsystems.ShooterSubsystem;

@TeleOp(name = "V6 Shooter/Feeder Tuner", group = "Tuning")
public final class ShooterFeederTuner extends OpMode {
    private enum Setting {
        RPM,
        P,
        D,
        TOLERANCE,
        STABILITY
    }

    private ShooterSubsystem shooter;
    private FeederSubsystem feeder;
    private VoltageSensor voltage;
    private String error;
    private double rpm = V6Settings.Shooter.NORMAL_RPM;
    private double p = V6Settings.Shooter.P;
    private double d = V6Settings.Shooter.D;
    private double tolerance = V6Settings.Shooter.READY_TOL_RPM;
    private long stability = V6Settings.Shooter.READY_STABLE_MS;
    private boolean recovery = V6Settings.Shooter.RECOVERY_ENABLED;
    private boolean previousUp, previousDown, previousLeft, previousRight, previousY;
    private boolean volleyStarted;
    private double minimumVolleyRpm = Double.NaN;
    private Setting selectedSetting = Setting.RPM;

    @Override
    public void init() {
        try {
            shooter = new ShooterSubsystem(hardwareMap);
            ShooterGateSubsystem gate =
                    V6Settings.Hardware.SHOOT_GATE_ENABLED
                            ? new ShooterGateSubsystem(hardwareMap)
                            : null;
            feeder = new FeederSubsystem(hardwareMap, gate);
            voltage =
                    hardwareMap.voltageSensor.iterator().hasNext()
                            ? hardwareMap.voltageSensor.iterator().next()
                            : null;
        } catch (RuntimeException failure) {
            error = failure.getMessage();
        }
        reportStatus();
    }

    @Override
    public void loop() {
        if (error != null) {
            telemetry.addData("Hardware error", error);
            telemetry.update();
            return;
        }

        handleControls();
        double batteryVolts = voltage == null ? 12.0 : voltage.getVoltage();
        shooter.enable(true);
        shooter.applyTestGains(p, d, rpm, tolerance, stability);
        shooter.update(batteryVolts);

        boolean feedRequested = gamepad1.right_trigger > 0.1 || gamepad1.right_bumper;
        feeder.requestForward(feedRequested, recovery);
        feeder.update(shooter);

        trackVolleyPerformance();
        reportStatus();
    }

    private void handleControls() {
        boolean up = gamepad1.dpad_up;
        boolean down = gamepad1.dpad_down;
        boolean left = gamepad1.dpad_left;
        boolean right = gamepad1.dpad_right;
        boolean y = gamepad1.y;

        if (up && !previousUp) cycleSetting(-1);
        if (down && !previousDown) cycleSetting(1);

        double step = gamepad1.left_bumper ? stepSize() * 5.0 : stepSize();
        if (left && !previousLeft) adjust(selectedSetting, -step);
        if (right && !previousRight) adjust(selectedSetting, step);

        if (y && !previousY) {
            recovery = !recovery;
        }

        previousUp = up;
        previousDown = down;
        previousLeft = left;
        previousRight = right;
        previousY = y;
    }

    private void cycleSetting(int delta) {
        Setting[] values = Setting.values();
        int nextIndex = (selectedSetting.ordinal() + delta + values.length) % values.length;
        selectedSetting = values[nextIndex];
    }

    private void adjust(Setting setting, double amount) {
        switch (setting) {
            case RPM:
                rpm = Math.max(100, Math.min(V6Settings.Shooter.MAX_RPM, rpm + amount));
                break;
            case P:
                p = Math.max(0, p + amount);
                break;
            case D:
                d = Math.max(0, d + amount);
                break;
            case TOLERANCE:
                tolerance = Math.max(1, tolerance + amount);
                break;
            case STABILITY:
                stability = (long) Math.max(0, stability + amount);
                break;
        }
    }

    private double stepSize() {
        switch (selectedSetting) {
            case RPM:
                return 25.0;
            case P:
                return 1.0;
            case D:
                return 0.1;
            case TOLERANCE:
                return 10.0;
            case STABILITY:
                return 25.0;
            default:
                return 1.0;
        }
    }

    private void trackVolleyPerformance() {
        if (feeder.state() == FeederSubsystem.State.FORWARD) {
            if (!volleyStarted) {
                volleyStarted = true;
                minimumVolleyRpm = shooter.actual();
                feeder.resetFeedTime();
            } else {
                minimumVolleyRpm = Math.min(minimumVolleyRpm, shooter.actual());
            }
        } else if (volleyStarted && !gamepad1.right_bumper && gamepad1.right_trigger <= 0.1) {
            volleyStarted = false;
        }
    }

    private void reportStatus() {
        telemetry.addData("Selected setting", "%s (D-pad UP/DOWN)", selectedSetting);
        telemetry.addData("Target RPM", "%.0f", rpm);
        telemetry.addData("Gains", "P=%.1f | D=%.1f", p, d);
        telemetry.addData("Ready band", "±%.0f RPM for %d ms", tolerance, stability);
        telemetry.addData("Recovery between shots", recovery ? "ON (Y to toggle)" : "OFF (Y to toggle)");
        telemetry.addLine("---------------------------------");
        if (shooter != null) {
            telemetry.addData("Actual RPM", "%.0f", shooter.actual());
            telemetry.addData("Shooter status", shooter.ready() ? "Ready" : "Spinning up");
        }
        if (feeder != null) {
            telemetry.addData("Feeder state", feeder.state().display);
            telemetry.addData("Active feed time", "%.2f s", feeder.forwardSeconds());
        }
        if (!Double.isNaN(minimumVolleyRpm)) {
            telemetry.addData("Lowest RPM during last volley", "%.0f", minimumVolleyRpm);
        }
        telemetry.update();
    }
}

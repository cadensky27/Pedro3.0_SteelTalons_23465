package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.tools;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

/** Standalone SDK OpMode. It initializes no robot subsystems or competition controls. */
@TeleOp(name = "Standalone V6 Servo Calibration", group = "Tuning")
public final class StandaloneServoCalibrator extends OpMode {
    private static final int SERVO_PORT = 0;
    private static final double STEP = .01;
    private Servo servo;
    private boolean up, down;
    private double position;

    @Override
    public void init() {
        // The SDK reports the hub connection separately from its PWM channel.
        // Compare the whole connection so port 0 on an Expansion Hub is ignored.
        for (LynxModule module : hardwareMap.getAll(LynxModule.class)) {
            if (!module.isParent() || !module.getSerialNumber().isEmbedded()) continue;
            for (Servo candidate : hardwareMap.getAll(Servo.class)) {
                if (candidate.getPortNumber() == SERVO_PORT
                        && module.getConnectionInfo().equals(candidate.getController().getConnectionInfo())) {
                    servo = candidate;
                    break;
                }
            }
        }
        if (servo == null) {
            telemetry.addLine("Configure a positional servo on Control Hub port 0 as shotRestrictor.");
        } else {
            telemetry.addData("Connection", servo.getConnectionInfo());
            telemetry.addLine("Play commands 0.00. Use D-pad up/down to adjust.");
        }
        telemetry.update();
    }

    @Override
    public void start() {
        position = 0;
        if (servo != null) servo.setPosition(position);
    }

    @Override
    public void loop() {
        if (servo == null) return;
        boolean nextUp = gamepad1.dpad_up;
        boolean nextDown = gamepad1.dpad_down;
        double delta = (nextUp && !up ? STEP : 0) - (nextDown && !down ? STEP : 0);
        if (delta != 0) {
            position = Math.max(0, Math.min(1, position + delta));
            servo.setPosition(position);
        }
        up = nextUp;
        down = nextDown;
        telemetry.addData("Port", SERVO_PORT);
        telemetry.addData("Position setting", "%.2f", position);
        telemetry.update();
    }
}

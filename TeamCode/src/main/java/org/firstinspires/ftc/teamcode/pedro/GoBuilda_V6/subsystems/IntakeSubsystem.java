package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.subsystems;

import com.qualcomm.robotcore.hardware.*;

import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.core.EventLog;

/** Intake DC motor plus exactly TWO optional CR side rollers, always coupled to intake. */
public final class IntakeSubsystem {
    private final DcMotorEx motor;
    private CRServo left, right;
    private int direction;

    public IntakeSubsystem(HardwareMap map, EventLog log) {
        motor = map.get(DcMotorEx.class, V6Settings.Hardware.INTAKE);
        // Reverse the hardware direction once for collect, outtake, and jam clear.
        motor.setDirection(DcMotorSimple.Direction.REVERSE);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        if (V6Settings.Hardware.SIDE_ROLLERS)
            try {
                left = map.get(CRServo.class, V6Settings.Hardware.ROLLER_LEFT);
                right = map.get(CRServo.class, V6Settings.Hardware.ROLLER_RIGHT);
            } catch (RuntimeException ex) {
                left = null;
                right = null;
                log.record("Side-roller pair disabled; main intake available: " + ex.getMessage());
            }
        setDirection(0);
    }

    /** Public: -1 reverse; 0 stop; +1 collect. */
    public void setDirection(int d) {
        direction = Integer.compare(d, 0);
        motor.setPower(
                direction > 0
                        ? V6Settings.Intake.FORWARD
                        : direction < 0 ? V6Settings.Intake.REVERSE : 0);
        if (left != null && right != null) {
            left.setPower(direction * V6Settings.Intake.LEFT_ROLLER);
            right.setPower(direction * V6Settings.Intake.RIGHT_ROLLER);
        }
    }

    public int direction() {
        return direction;
    }

    public void stop() {
        setDirection(0);
    }
}

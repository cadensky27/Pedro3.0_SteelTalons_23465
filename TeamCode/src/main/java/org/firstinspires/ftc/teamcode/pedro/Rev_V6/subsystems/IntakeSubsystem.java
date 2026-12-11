package org.firstinspires.ftc.teamcode.pedro.Rev_V6.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.pedro.Rev_V6.config.V6Settings;

/** One REV intake motor. Positive logical direction collects, negative ejects. */
public final class IntakeSubsystem {
    private final DcMotorEx motor;
    private int direction;

    public IntakeSubsystem(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, V6Settings.Hardware.INTAKE);
        motor.setDirection(V6Settings.Hardware.INTAKE_DIRECTION);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        stop();
    }

    public void setDirection(int requested) {
        direction = Integer.compare(requested, 0);
        motor.setPower(direction > 0 ? V6Settings.Intake.FORWARD
                : direction < 0 ? V6Settings.Intake.REVERSE : 0);
    }

    public int direction() { return direction; }

    public void stop() { setDirection(0); }
}

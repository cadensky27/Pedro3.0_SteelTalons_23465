package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.subsystems;

import com.qualcomm.robotcore.hardware.*;

import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;

/** Exactly TWO positional servos; each has independent calibration values. */
public final class FlowerArmSubsystem {
    private final Servo left, right;
    private V6Settings.ArmPosition position = V6Settings.Accessories.ARM_START;

    public FlowerArmSubsystem(HardwareMap h) {
        left = h.get(Servo.class, V6Settings.Hardware.ARM_LEFT);
        right = h.get(Servo.class, V6Settings.Hardware.ARM_RIGHT);
    }

    public void moveTo(V6Settings.ArmPosition p) {
        position = p;
        switch (p) {
            case UP:
                left.setPosition(V6Settings.Accessories.ARM_LEFT_UP);
                right.setPosition(V6Settings.Accessories.ARM_RIGHT_UP);
                break;
            case PARTIAL:
                left.setPosition(V6Settings.Accessories.ARM_LEFT_PARTIAL);
                right.setPosition(V6Settings.Accessories.ARM_RIGHT_PARTIAL);
                break;
            case DOWN:
                left.setPosition(V6Settings.Accessories.ARM_LEFT_DOWN);
                right.setPosition(V6Settings.Accessories.ARM_RIGHT_DOWN);
                break;
        }
    }

    public void cycle() {
        moveTo(
                position == V6Settings.ArmPosition.UP
                        ? V6Settings.ArmPosition.PARTIAL
                        : position == V6Settings.ArmPosition.PARTIAL
                                ? V6Settings.ArmPosition.DOWN
                                : V6Settings.ArmPosition.UP);
    }

    public V6Settings.ArmPosition position() {
        return position;
    }
}

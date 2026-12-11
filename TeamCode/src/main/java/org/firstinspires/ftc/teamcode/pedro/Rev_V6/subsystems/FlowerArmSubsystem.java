package org.firstinspires.ftc.teamcode.pedro.Rev_V6.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Rev_V6.config.V6Settings;

/** The two sides share a command and keep separate, potentially mirrored endpoints. */
public final class FlowerArmSubsystem {
    private final Servo left;
    private final Servo right;
    private V6Settings.ArmPosition position;

    public FlowerArmSubsystem(HardwareMap hardwareMap) {
        if (!validPair(V6Settings.Accessories.ARM_LEFT_UP, V6Settings.Accessories.ARM_LEFT_DOWN)
                || !validPair(V6Settings.Accessories.ARM_RIGHT_UP, V6Settings.Accessories.ARM_RIGHT_DOWN)) {
            // Defaults remain placeholders. Do not move the linkage with unverified endpoints.
            throw new IllegalStateException("Set distinct Up and Down endpoints for both servos");
        }
        left = hardwareMap.get(Servo.class, V6Settings.Hardware.ARM_LEFT);
        right = hardwareMap.get(Servo.class, V6Settings.Hardware.ARM_RIGHT);
    }

    private static boolean validPair(double up, double down) {
        return up >= 0 && up <= 1 && down >= 0 && down <= 1 && up != down;
    }

    public void moveTo(V6Settings.ArmPosition requested) {
        if (requested == position) return;
        boolean up = requested == V6Settings.ArmPosition.UP;
        left.setPosition(up ? V6Settings.Accessories.ARM_LEFT_UP : V6Settings.Accessories.ARM_LEFT_DOWN);
        right.setPosition(up ? V6Settings.Accessories.ARM_RIGHT_UP : V6Settings.Accessories.ARM_RIGHT_DOWN);
        position = requested;
    }

    public V6Settings.ArmPosition position() { return position; }
}

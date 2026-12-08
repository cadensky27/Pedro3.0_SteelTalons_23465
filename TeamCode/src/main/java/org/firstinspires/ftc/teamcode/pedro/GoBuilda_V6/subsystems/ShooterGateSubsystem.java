package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.subsystems;

import com.qualcomm.robotcore.hardware.*;

import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;

/** Exactly ONE positional shot restrictor servo; NOT the future shot-blocker release. */
public final class ShooterGateSubsystem {
    private final Servo servo;
    // Null means no servo position has been commanded yet. The first close must still move it.
    private Boolean opened;

    public static boolean hasCalibratedPositions() {
        double open = V6Settings.Accessories.SHOOT_GATE_OPEN;
        double closed = V6Settings.Accessories.SHOOT_GATE_CLOSED;
        return open >= 0 && open <= 1 && closed >= 0 && closed <= 1 && open != closed;
    }

    public ShooterGateSubsystem(HardwareMap h) {
        servo = h.get(Servo.class, V6Settings.Hardware.SHOOT_GATE);
    }

    public void open() {
        if (Boolean.TRUE.equals(opened)) return;
        servo.setPosition(V6Settings.Accessories.SHOOT_GATE_OPEN);
        opened = true;
    }

    public void close() {
        if (Boolean.FALSE.equals(opened)) return;
        servo.setPosition(V6Settings.Accessories.SHOOT_GATE_CLOSED);
        opened = false;
    }

    public boolean isOpen() {
        return Boolean.TRUE.equals(opened);
    }
}

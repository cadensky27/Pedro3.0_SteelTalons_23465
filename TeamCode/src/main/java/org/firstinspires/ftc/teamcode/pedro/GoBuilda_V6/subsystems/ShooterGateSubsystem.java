package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;

/** Positional shot restrictor with an optional small TeleOp-only idle jog. */
public final class ShooterGateSubsystem {
    private final Servo servo;
    // The first close must command the servo even before any shot has been requested.
    private Boolean opened;
    private long idleSince = System.nanoTime();
    private long jogStartedAt = -1;

    public static boolean hasCalibratedPositions() {
        double open = V6Settings.Accessories.SHOOT_GATE_OPEN;
        double closed = V6Settings.Accessories.SHOOT_GATE_CLOSED;
        return open >= 0 && open <= 1 && closed >= 0 && closed <= 1 && open != closed;
    }

    public ShooterGateSubsystem(HardwareMap hardwareMap) {
        servo = hardwareMap.get(Servo.class, V6Settings.Hardware.SHOOT_GATE);
        if (servo.getPortNumber() != V6Settings.Hardware.SHOOT_GATE_PORT) {
            throw new IllegalStateException(
                    "Shot restrictor must be on servo port " + V6Settings.Hardware.SHOOT_GATE_PORT);
        }
    }

    public void open() {
        jogStartedAt = -1;
        if (Boolean.TRUE.equals(opened)) return;
        servo.setPosition(V6Settings.Accessories.SHOOT_GATE_OPEN);
        opened = true;
    }

    public void close() {
        boolean wasJogging = jogStartedAt >= 0;
        jogStartedAt = -1;
        if (Boolean.FALSE.equals(opened) && !wasJogging) return;
        servo.setPosition(V6Settings.Accessories.SHOOT_GATE_CLOSED);
        opened = false;
        idleSince = System.nanoTime();
    }

    public boolean isOpen() {
        return Boolean.TRUE.equals(opened);
    }

    /** Move only during idle TeleOp. A shot, reverse, or stop owns the gate immediately. */
    public void updateIdleJog() {
        if (!Boolean.FALSE.equals(opened)) return;
        if (!V6Settings.Accessories.GATE_IDLE_JOG_ENABLED) {
            if (jogStartedAt >= 0) close();
            return;
        }

        long now = System.nanoTime();
        if (jogStartedAt >= 0) {
            if ((now - jogStartedAt) / 1_000_000L
                    >= V6Settings.Accessories.GATE_IDLE_JOG_DWELL_MS) close();
            return;
        }
        if ((now - idleSince) / 1_000_000L
                < V6Settings.Accessories.GATE_IDLE_JOG_INTERVAL_MS) return;

        double closed = V6Settings.Accessories.SHOOT_GATE_CLOSED;
        double openingTravel = V6Settings.Accessories.SHOOT_GATE_OPEN - closed;
        // Even a mistuned jog cannot command the gate all the way to its open endpoint.
        double travel = Math.min(Math.max(0, V6Settings.Accessories.GATE_IDLE_JOG_TRAVEL),
                Math.abs(openingTravel) * .25);
        if (travel == 0) return;
        servo.setPosition(closed + Math.copySign(travel, openingTravel));
        jogStartedAt = now;
    }
}

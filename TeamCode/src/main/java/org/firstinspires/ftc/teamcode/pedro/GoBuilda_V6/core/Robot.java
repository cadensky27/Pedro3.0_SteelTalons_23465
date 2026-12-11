package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.core;

import com.qualcomm.robotcore.hardware.*;

import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.subsystems.*;

/** Single composition root for MECHANISMS; Pedro follower belongs to OpMode. */
public final class Robot {
    public final EventLog events = new EventLog();
    public final IntakeSubsystem intake;
    public final ShooterSubsystem shooter;
    public final FeederSubsystem feeder;
    public final FlowerArmSubsystem arm;
    public final SortingGateSubsystem sorter;
    public final ShooterGateSubsystem gate;
    private final boolean gateOnly;
    private final VoltageSensor voltage;
    private String critical = "";

    public Robot(HardwareMap h) {
        voltage = h.voltageSensor.iterator().hasNext() ? h.voltageSensor.iterator().next() : null;
        IntakeSubsystem i = null;
        ShooterSubsystem s = null;
        FeederSubsystem f = null;
        try {
            i = new IntakeSubsystem(h, events);
        } catch (RuntimeException e) {
            critical += "INTAKE " + V6Settings.Hardware.INTAKE + ": " + e.getMessage() + "; ";
        }
        try {
            s = new ShooterSubsystem(h);
        } catch (RuntimeException e) {
            critical += "SHOOTER " + V6Settings.Hardware.SHOOTER + ": " + e.getMessage() + "; ";
        }
        FlowerArmSubsystem a = V6Settings.Hardware.FLOWER_ARM ? mapArm(h) : null;
        SortingGateSubsystem so = V6Settings.Hardware.SORT_GATE_ENABLED ? mapSort(h) : null;
        V6Settings.FeederMode mode = V6Settings.Hardware.FEEDER_MODE;
        ShooterGateSubsystem g = mode.usesGate() ? mapGate(h) : null;
        CRServo wheel = mode.usesWheel() ? h.tryGet(CRServo.class, V6Settings.Hardware.FEEDER) : null;
        try {
            if (wheel != null && wheel.getPortNumber() != V6Settings.Hardware.FEEDER_PORT) {
                wheel.setPower(0);
                critical += "FEEDER must be on servo port " + V6Settings.Hardware.FEEDER_PORT + "; ";
            } else if (wheel == null && mode.usesWheel()) {
                critical += "FEEDER " + V6Settings.Hardware.FEEDER + ": missing CR servo; ";
            } else if (wheel != null && mode.usesGate() && g == null) {
                // The configured gate failed to initialize. Do not feed into an unknown gate
                // position.
                wheel.setPower(0);
                critical += "FEEDER blocked by shot-restrictor error; ";
            } else if (wheel != null) {
                f = new FeederSubsystem(h, g);
            }
        } catch (RuntimeException e) {
            critical += "FEEDER " + V6Settings.Hardware.FEEDER + ": " + e.getMessage() + "; ";
        }
        // A failed feeder must not silently turn a combined setup into gate-only mode.
        gateOnly = mode == V6Settings.FeederMode.GATE_ONLY;
        intake = i;
        shooter = s;
        feeder = f;
        arm = a;
        sorter = so;
        gate = g;
    }

    private FlowerArmSubsystem mapArm(HardwareMap h) {
        try {
            return new FlowerArmSubsystem(h);
        } catch (RuntimeException e) {
            events.record("Arm OFF: " + e.getMessage());
            return null;
        }
    }

    private SortingGateSubsystem mapSort(HardwareMap h) {
        try {
            return new SortingGateSubsystem(h);
        } catch (RuntimeException e) {
            events.record("Sorter OFF: " + e.getMessage());
            return null;
        }
    }

    private ShooterGateSubsystem mapGate(HardwareMap h) {
        try {
            if (!ShooterGateSubsystem.hasCalibratedPositions()) {
                throw new IllegalStateException("Configure distinct open and closed positions");
            }
            ShooterGateSubsystem restrictor = new ShooterGateSubsystem(h);
            restrictor.close();
            return restrictor;
        } catch (RuntimeException e) {
            critical +=
                    "SHOT RESTRICTOR "
                            + V6Settings.Hardware.SHOOT_GATE
                            + ": "
                            + e.getMessage()
                            + "; ";
            return null;
        }
    }

    public boolean usesGateOnly() {
        return gateOnly;
    }

    public boolean healthy() {
        return critical.isEmpty();
    }

    public String critical() {
        return critical;
    }

    public double voltage() {
        return voltage == null ? 12 : voltage.getVoltage();
    }

    /** Call on Play, not INIT, to set optional positional servos. */
    public void startTeleOp() {
        stop();
        if (shooter != null) shooter.preset(V6Settings.Preset.NORMAL);
        if (arm != null) arm.moveTo(V6Settings.Accessories.ARM_START);
        if (sorter != null) sorter.setUp(V6Settings.Accessories.SORT_START_UP);
    }

    public void startAuto(V6Settings.ArmPosition armPosition) {
        startTeleOp();
        if (arm != null) arm.moveTo(armPosition);
        if (sorter != null) sorter.setUp(true);
    }

    public void update() {
        if (shooter != null) shooter.update(voltage());
        if (feeder != null) feeder.update(shooter);
    }

    public void stopShooter() {
        if (shooter != null) shooter.enable(false);
        if (feeder != null) feeder.stop();
        if (gate != null) gate.close();
    }

    // Put every installed mechanism in its safe stopped state.
    public void stop() {
        if (intake != null) intake.stop();
        if (feeder != null) feeder.stop();
        if (gate != null) gate.close();
        if (shooter != null) shooter.enable(false);
    }
}

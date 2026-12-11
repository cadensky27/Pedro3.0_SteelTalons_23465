package org.firstinspires.ftc.teamcode.pedro.Rev_V6.core;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.pedro.Rev_V6.config.V6Settings;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.subsystems.FeederSubsystem;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.subsystems.FlowerArmSubsystem;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.subsystems.ShooterSubsystem;

/** REV mechanism assembly. The feeder is a continuous-rotation servo. */
public final class Robot {
    public final EventLog events = new EventLog();
    public final IntakeSubsystem intake;
    public final ShooterSubsystem shooter;
    public final FeederSubsystem feeder;
    public final FlowerArmSubsystem arm;
    private final VoltageSensor voltage;
    private String critical = "";

    public Robot(HardwareMap hardwareMap) {
        voltage = hardwareMap.voltageSensor.iterator().hasNext()
                ? hardwareMap.voltageSensor.iterator().next() : null;
        intake = mapRequired("INTAKE", () -> new IntakeSubsystem(hardwareMap));
        shooter = mapRequired("SHOOTER", () -> new ShooterSubsystem(hardwareMap));
        feeder = mapRequired("FEEDER", () -> new FeederSubsystem(hardwareMap));
        arm = mapArm(hardwareMap);
    }

    private <T> T mapRequired(String device, java.util.function.Supplier<T> factory) {
        try {
            return factory.get();
        } catch (RuntimeException failure) {
            critical += device + ": " + failure.getMessage() + "; ";
            return null;
        }
    }

    private FlowerArmSubsystem mapArm(HardwareMap hardwareMap) {
        if (!V6Settings.Hardware.FLOWER_ARM) return null;
        try {
            return new FlowerArmSubsystem(hardwareMap);
        } catch (RuntimeException failure) {
            events.record("Flower arms inactive: " + failure.getMessage());
            return null;
        }
    }

    public boolean healthy() { return critical.isEmpty(); }

    public String critical() { return critical; }

    public double voltage() { return voltage == null ? 12 : voltage.getVoltage(); }

    public void startTeleOp() { startAuto(V6Settings.Accessories.ARM_START); }

    public void startAuto(V6Settings.ArmPosition armPosition) {
        stop();
        if (shooter != null) shooter.preset(V6Settings.Preset.NORMAL);
        if (arm != null) arm.moveTo(armPosition);
    }

    public void update() {
        if (shooter != null) shooter.update(voltage());
        if (feeder != null) feeder.update(shooter);
    }

    public void stopShooter() {
        if (feeder != null) feeder.stop();
        if (shooter != null) shooter.enable(false);
    }

    public void stop() {
        if (intake != null) intake.stop();
        stopShooter();
    }
}

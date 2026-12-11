package org.firstinspires.ftc.teamcode.pedro.Rev_V6.teleop;

import static org.firstinspires.ftc.teamcode.pedro.Rev_V6.teleop.Binding.Button.*;
import static org.firstinspires.ftc.teamcode.pedro.Rev_V6.teleop.Binding.Mode.*;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.pedro.Rev_V6.Constants_REV;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.config.V6Settings;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.config.V6Settings.ArmPosition;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.config.V6Settings.Destination;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.core.MatchHandoff;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.core.Robot;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.navigation.FieldLibrary;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.navigation.Navigator;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.subsystems.ManualMecanumDrive;

/** REV controls use V6 bindings. The operator layout is shared by both TeleOps. */
public abstract class BaseTeleOp extends OpMode {
    // Gamepad 1 always owns driving, manual intake, and navigation.
    private final Binding intake = new Binding(RT, HOLD);
    private final Binding outtake = new Binding(LT, HOLD);
    private final Binding slow = new Binding(L3, TOGGLE);
    private final Binding shootOne = new Binding(A, PRESS);
    private final Binding shootTwo = new Binding(B, PRESS);
    private final Binding garden = new Binding(X, PRESS);
    private final Binding loading = new Binding(Y, PRESS);
    private final Chord robotCentricChord = new Chord();

    // Gamepad 1 in single-driver, Gamepad 2 in two-driver.
    private final Binding shooter = new Binding(LB, TOGGLE);
    private final Binding feed = new Binding(RB, TOGGLE);
    private final Binding feederReverse = new Binding(LEFT, HOLD);
    private final Binding cyclePreset = new Binding(RIGHT, PRESS);
    private final Binding raiseArm = new Binding(UP, PRESS);
    private final Binding lowerArm = new Binding(DOWN, PRESS);
    private final Binding rpmUp = new Binding(UP, PRESS);
    private final Binding rpmDown = new Binding(DOWN, PRESS);
    private final Binding rpmLeft = new Binding(LEFT, PRESS);
    private final Binding rpmRight = new Binding(RIGHT, PRESS);

    private Robot robot;
    private Follower follower;
    private DriveControl drive;
    private ManualMecanumDrive manualDrive;
    private Navigator navigator;
    private Navigator.Result lastNavigationResult = Navigator.Result.IDLE;
    private boolean poseAvailable;
    private String poseSource = "Robot-centric fallback";
    private String driveError;
    private long lastTelemetry;

    protected abstract boolean twoDrivers();

    @Override
    public final void init() {
        robot = new Robot(hardwareMap);
        Pose handoff = MatchHandoff.consume();
        if (V6Settings.Drive.PEDRO_ENABLED) {
            try {
                follower = Constants_REV.create(hardwareMap);
                drive = new DriveControl(follower);
                navigator = new Navigator(follower);
                configurePose(handoff);
            } catch (RuntimeException failure) {
                robot.events.record("Pedro unavailable: " + failure.getMessage());
                follower = null;
                drive = null;
                navigator = null;
                poseAvailable = false;
                poseSource = "Robot-centric fallback";
            }
        }
        if (follower == null) {
            try {
                manualDrive = new ManualMecanumDrive(hardwareMap);
            } catch (RuntimeException failure) {
                driveError = failure.getMessage();
            }
        }
        report();
    }

    private void configurePose(Pose handoff) {
        if (handoff != null) {
            follower.setPose(handoff);
            poseAvailable = true;
            poseSource = "AUTO HANDOFF";
            return;
        }
        Destination start = V6Settings.Navigation.FALLBACK_START_POSE;
        Pose fallback = FieldLibrary.at(start);
        if (fallback != null) follower.setPose(fallback);
        // The library pose is assumed, so navigation stays disabled unless explicitly trusted.
        poseAvailable = fallback != null && V6Settings.Navigation.TRUST_FALLBACK_POSITION_FOR_NAV;
        poseSource = "FALLBACK: " + start + (poseAvailable ? " (trusted)" : " (unverified)");
    }

    @Override
    public final void init_loop() { report(); }

    @Override
    public final void start() {
        if (driveError == null) robot.startTeleOp();
    }

    @Override
    public final void loop() {
        if (driveError != null) {
            robot.stop();
            report();
            return;
        }
        updateDrive();
        if (robot.intake != null) {
            int direction = (intake.read(gamepad1) ? 1 : 0) - (outtake.read(gamepad1) ? 1 : 0);
            robot.intake.setDirection(direction);
        }
        Gamepad operator = twoDrivers() ? gamepad2 : gamepad1;
        updateMechanisms(operator);
        robot.update();
        if (robot.shooter != null && robot.shooter.consumeReadyEvent() && V6Settings.Feedback.READY) {
            rumble(operator, V6Settings.Feedback.READY_MS);
        }
        long now = System.nanoTime();
        if ((now - lastTelemetry) / 1_000_000L >= V6Settings.Telemetry.REFRESH_MS) {
            lastTelemetry = now;
            report();
        }
    }

    private void updateDrive() {
        boolean reduced = slow.read(gamepad1);
        double forward = -gamepad1.left_stick_y;
        double strafe = -gamepad1.left_stick_x;
        double turn = gamepad1.right_stick_x;
        if (manualDrive != null) {
            manualDrive.driveRobotCentric(DriveControl.shape(forward), DriveControl.shape(strafe),
                    DriveControl.shape(turn), reduced ? V6Settings.Drive.SLOW : V6Settings.Drive.FAST);
            return;
        }

        drive.setSlow(reduced);
        boolean emergency = robotCentricChord.step(gamepad1.options,
                gamepad1.right_stick_button && !gamepad1.share, V6Settings.Drive.CHORD_MS);
        if (emergency && drive.forceRobotCentric() && V6Settings.Feedback.MODE) {
            rumble(gamepad1, V6Settings.Feedback.MODE_MS);
        }

        double input = Math.max(Math.abs(forward), Math.max(Math.abs(strafe), Math.abs(turn)));
        Destination destination = readDestination();
        if (emergency || input > V6Settings.Drive.NAV_CANCEL_DEADZONE) {
            navigator.cancel();
        } else if (destination != null && poseAvailable && V6Settings.Navigation.ENABLE) {
            navigator.start(destination, true);
        }
        // Only one source writes drivetrain commands: active Navigator or manual drive/idle hold.
        if (!navigator.active()) drive.manual(forward, strafe, turn, poseAvailable);
        follower.update();
        navigator.update();
        Navigator.Result result = navigator.result();
        if (result != lastNavigationResult) {
            if (result == Navigator.Result.SUCCESS && V6Settings.Feedback.NAV_SUCCESS) {
                rumble(gamepad1, V6Settings.Feedback.NAV_SUCCESS_MS);
            } else if (result == Navigator.Result.FAILED && V6Settings.Feedback.NAV_FAILURE) {
                rumble(gamepad1, V6Settings.Feedback.NAV_FAILURE_MS);
            }
            lastNavigationResult = result;
        }
    }

    private Destination readDestination() {
        boolean allowed = !gamepad1.share && !gamepad1.options;
        boolean first = shootOne.read(gamepad1, allowed);
        boolean second = shootTwo.read(gamepad1, allowed);
        boolean third = garden.read(gamepad1, allowed);
        boolean fourth = loading.read(gamepad1, allowed);
        if (first) return Destination.SHOOT_1;
        if (second) return Destination.SHOOT_2;
        if (third) return Destination.GARDEN;
        return fourth ? Destination.LOADING : null;
    }

    private void updateMechanisms(Gamepad operator) {
        boolean shooting = shooter.read(operator) && robot.shooter != null;
        boolean spinningBeforeUpdate = robot.shooter != null && robot.shooter.enabled();
        if (robot.shooter != null) robot.shooter.enable(shooting);

        // Read both sets of bindings each loop so a held button cannot fire after Share is released.
        boolean plain = !operator.share;
        boolean reverse = feederReverse.read(operator, plain);
        boolean preset = cyclePreset.read(operator, plain);
        boolean raise = raiseArm.read(operator, plain);
        boolean lower = lowerArm.read(operator, plain);
        int trim = (rpmUp.read(operator, !plain) ? 25 : 0)
                - (rpmDown.read(operator, !plain) ? 25 : 0)
                - (rpmLeft.read(operator, !plain) ? 10 : 0)
                + (rpmRight.read(operator, !plain) ? 10 : 0);

        if (robot.shooter != null) {
            if (preset) robot.shooter.cycle();
            if (trim != 0 && V6Settings.Shooter.RPM_ADJUST_ENABLED) robot.shooter.adjust(trim);
        }
        if (robot.arm != null && raise != lower) {
            robot.arm.moveTo(raise ? ArmPosition.UP : ArmPosition.DOWN);
        }

        // Neither toggled feed nor a held RB may survive shooter-off or a reverse request.
        if (!shooting || reverse) feed.clearUntilReleased(operator);
        boolean forward = feed.read(operator, shooting && !reverse);
        if (robot.feeder != null) {
            // Shooter-off wins on the transition; a separate reverse request can run while off.
            boolean reversed = reverse && (shooting || !spinningBeforeUpdate);
            robot.feeder.reverseHeld(reversed);
            if (!reversed) robot.feeder.requestForward(forward, V6Settings.Shooter.RECOVERY_ENABLED);
        }
    }

    private static void rumble(Gamepad pad, int ms) {
        double power = V6Settings.Feedback.POWER;
        pad.rumble(power, power, ms);
    }

    private void report() {
        if (driveError != null) telemetry.addData("Drive error", driveError);
        if (!robot.healthy()) telemetry.addData("Hardware", robot.critical());
        telemetry.addData("Drive", drive != null && drive.fieldCentric(poseAvailable)
                ? "Field-centric" : "Robot-centric");
        telemetry.addData("Pose source", poseSource);
        if (navigator != null) telemetry.addData("Navigator", navigator.result());
        if (robot.shooter != null) {
            telemetry.addData("Shooter RPM", "%.0f / %.0f", robot.shooter.actual(), robot.shooter.target());
        }
        if (robot.feeder != null) telemetry.addData("Feeder", robot.feeder.state().display);
        telemetry.addData("RPM interlock", V6Settings.Shooter.RPM_INTERLOCK_ENABLED ? "On" : "Off");
        telemetry.addData("Flower arms", robot.arm == null ? "Inactive" : robot.arm.position());
        for (String event : robot.events.all()) telemetry.addLine(event);
        telemetry.update();
    }

    @Override
    public final void stop() {
        if (robot != null) robot.stop();
        if (manualDrive != null) manualDrive.stop();
        if (follower != null) {
            follower.manual(0, 0, 0);
            follower.update();
        }
    }
}

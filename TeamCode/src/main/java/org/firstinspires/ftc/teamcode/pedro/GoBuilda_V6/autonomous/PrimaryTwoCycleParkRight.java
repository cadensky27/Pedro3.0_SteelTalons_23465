package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.autonomous;

import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.*;

import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.commands.MechanismCommands;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;

// Disabled for the front-shooter rebuild. Restore this original routine when ready to retune it.
@Disabled
@Autonomous(name = "Primary-Shoot-Intake Garden-Shoot-Park Right", group = "BIOBUZZ V6")
public final class PrimaryTwoCycleParkRight extends BaseAuto {
    // ROUTINE SETTINGS
    private static final ParkPolicy PARK_POLICY = new ParkPolicy(25_000, 2, 5);
    private static final long PARTNER_DELAY_MS = 2000;
    private static final long SPINUP_DELAY_MS = V6Settings.Feeder.READY_TIMEOUT_MS;
    private static final long FEED_WALL_TIMEOUT_MS = V6Settings.Feeder.FEED_WALL_TIMEOUT_MS;
    private static final V6Settings.Preset FIRST_SHOOTER_PRESET = V6Settings.Preset.NORMAL;
    private static final V6Settings.Preset SECOND_SHOOTER_PRESET = V6Settings.Preset.NORMAL;
    private static final long FIRST_FEED_MS = 2800;
    private static final long SECOND_FEED_MS = 2800;
    private static final long GARDEN_COLLECTION_WAIT_MS = 2000;

    // FIELD POSES — inches and degrees in the shared Red-authored field frame.
    private final PoseFactory poses = PoseFactory.degrees();
    private final Pose startPose = poses.of(59.0, 133.0, 90);
    private final Pose shootPose = poses.of(58.0, 133.5, 90);
    private final Pose gardenCollectionPose = poses.of(10.0, 12.0, 270);
    private final Pose gardenShootPose = poses.of(14.0, 126.8, 135);
    private final Pose parkPose = poses.of(9.0, 92.0, 0);

    @Override
    protected ParkPolicy parkPolicy() {
        return PARK_POLICY;
    }

    @Override
    protected Pose startingPose() {
        return startPose;
    }

    @Override
    protected Pose parkStartPose() {
        return gardenShootPose;
    }

    @Override
    protected Command parkRoute() {
        Path route = Paths.line(gardenShootPose, parkPose).linear(gardenShootPose, parkPose);
        return follow(follower, route);
    }

    @Override
    protected Command buildRoutine() {
        return sequential(
                waitMilliseconds(PARTNER_DELAY_MS),
                follow(follower, startToShootPath()),
                shootWithIntake(FIRST_SHOOTER_PRESET, FIRST_FEED_MS),
                follow(follower, shootToGardenPath()),
                waitMilliseconds(GARDEN_COLLECTION_WAIT_MS),
                MechanismCommands.intakeStop(robot),
                follow(follower, gardenToSecondShootPath()),
                shootWithIntake(SECOND_SHOOTER_PRESET, SECOND_FEED_MS),
                park()
        );
    }

    /** Both volleys use the existing timed spin-up, with the intake running. */
    private Command shootWithIntake(V6Settings.Preset preset, long feedMs) {
        return sequential(
                MechanismCommands.preset(robot, preset),
                MechanismCommands.intakeStart(robot),
                MechanismCommands.shooterOn(robot),
                waitMilliseconds(SPINUP_DELAY_MS),
                MechanismCommands.feederForMs(robot, feedMs, FEED_WALL_TIMEOUT_MS, false),
                MechanismCommands.shooterOff(robot),
                MechanismCommands.intakeStop(robot)
        );
    }

    private Path startToShootPath() {
        return Paths.line(startPose, shootPose).linear(startPose, shootPose);
    }

    private Path shootToGardenPath() {
        return Paths.line(shootPose, gardenCollectionPose).linear(shootPose, gardenCollectionPose);
    }

    private Path gardenToSecondShootPath() {
        return Paths.line(gardenCollectionPose, gardenShootPose).linear(gardenCollectionPose, gardenShootPose);
    }
}

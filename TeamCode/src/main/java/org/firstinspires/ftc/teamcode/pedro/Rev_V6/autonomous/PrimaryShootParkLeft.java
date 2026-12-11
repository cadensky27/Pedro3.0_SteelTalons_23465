package org.firstinspires.ftc.teamcode.pedro.Rev_V6.autonomous;

import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.navigation.FieldLibrary;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.config.V6Settings.Destination;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.pedro.Rev_V6.commands.MechanismCommands;
import org.firstinspires.ftc.teamcode.pedro.Rev_V6.config.V6Settings;

@Autonomous(name = "REV Primary-Shoot-Park Left", group = "REV BIOBUZZ V6")
public final class PrimaryShootParkLeft extends BaseAuto {
    // ROUTINE SETTINGS
    private static final long PARTNER_DELAY_MS = 2000;
    private static final ParkPolicy PARK_POLICY = new ParkPolicy(25_000, 2, 5);
    private static final long SPINUP_DELAY_MS = 3_500;
    private static final long FEED_WALL_TIMEOUT_MS = 6_000;
    private static final V6Settings.Preset SHOT_PRESET = V6Settings.Preset.NORMAL;
    private static final long FEED_MS = 5000;

    // FIELD POSES — inches and degrees in the shared Red-authored field frame.
    private final PoseFactory poses = PoseFactory.degrees();
    // Shared start. Shoot routines also fire their preload from this pose.
    private final Pose startPose = FieldLibrary.require(Destination.START_PRIMARY);
    private final Pose parkApproachPose = poses.of(57.4954, 94.6935, 270);
    // Share the park endpoint across routines. Keep any approach and curve points local.
    private final Pose parkPose = FieldLibrary.require(Destination.PARK_LEFT);
    private final Pose parkControlPoint = poses.of(59.7877, 131.0324, 0);

    @Override
    protected ParkPolicy parkPolicy() {
        return PARK_POLICY;
    }

    @Override
    protected Pose startingPose() {
        return startPose;
    }

    // MATCH SEQUENCE — Ivy runs these actions from top to bottom.
    @Override
    protected Command buildRoutine() {
        return sequential(
                waitMilliseconds(PARTNER_DELAY_MS),
                MechanismCommands.preset(robot, SHOT_PRESET),
                MechanismCommands.intakeStart(robot),
                MechanismCommands.shooterOn(robot),
                waitMilliseconds(SPINUP_DELAY_MS),
                MechanismCommands.feederForMs(robot, FEED_MS, FEED_WALL_TIMEOUT_MS, false),
                MechanismCommands.intakeStop(robot),
                MechanismCommands.shooterOff(robot),
                park());
    }

    // PEDRO PATHS — adjacent segments reuse their common pose.
    private Path pathToParkApproach() {
        return Paths.line(startPose, parkApproachPose).linear(startPose, parkApproachPose);
    }

    @Override
    protected Pose parkStartPose() {
        return startPose;
    }

    @Override
    protected Command parkRoute() {
        return sequential(follow(follower, pathToParkApproach()), follow(follower, pathToPark()));
    }

    private Path pathToPark() {
        return Paths.curve(parkApproachPose, parkControlPoint, parkPose)
                .linear(parkApproachPose, parkPose);
    }
}

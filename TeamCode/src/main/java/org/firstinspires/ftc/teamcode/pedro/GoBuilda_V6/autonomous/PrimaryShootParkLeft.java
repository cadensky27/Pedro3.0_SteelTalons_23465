package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.autonomous;

import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.commands.MechanismCommands;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;

@Autonomous(name = "Primary-Shoot-Park Left", group = "BIOBUZZ V6")
public final class PrimaryShootParkLeft extends BaseAuto {
    // ROUTINE SETTINGS
    private static final long PARTNER_DELAY_MS = 2000;
    private static final long SPINUP_DELAY_MS = V6Settings.Feeder.READY_TIMEOUT_MS;
    private static final long FEED_WALL_TIMEOUT_MS = V6Settings.Feeder.FEED_WALL_TIMEOUT_MS;
    private static final V6Settings.Preset SHOT_PRESET = V6Settings.Preset.NORMAL;
    private static final long FEED_MS = 5000;

    // FIELD POSES — inches and degrees in the shared Red-authored field frame.
    private final PoseFactory poses = PoseFactory.degrees();
    private final Pose startPose = poses.of(58.2431, 7.6262, 270);
    private final Pose parkApproachPose = poses.of(57.4954, 94.6935, 270);
    private final Pose parkPose = poses.of(12.3968, 121.0203, 0);
    private final Pose parkControlPoint = poses.of(59.7877, 131.0324, 0);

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

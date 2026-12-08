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

@Autonomous(name = "Primary-Shoot-Park Right", group = "BIOBUZZ V6")
public final class PrimaryShootParkRight extends BaseAuto {
    // ROUTINE SETTINGS
    private static final long SPINUP_DELAY_MS = V6Settings.Feeder.READY_TIMEOUT_MS;
    private static final long FEED_WALL_TIMEOUT_MS = V6Settings.Feeder.FEED_WALL_TIMEOUT_MS;
    private static final V6Settings.Preset SHOT_PRESET = V6Settings.Preset.NORMAL;
    private static final long FEED_MS = 5000;

    // FIELD POSES — inches and degrees in the shared Red-authored field frame.
    private final PoseFactory poses = PoseFactory.degrees();
    private final Pose startPose = poses.of(57.4954, 9.4954, 270);
    private final Pose parkPose = poses.of(12.0733, 93.1982, 0);
    private final Pose parkControlPoint = poses.of(14.8677, 39.4808, 0);

    @Override
    protected Pose startingPose() {
        return startPose;
    }

    // MATCH SEQUENCE — Ivy runs these actions from top to bottom.
    @Override
    protected Command buildRoutine() {
        return sequential(
                MechanismCommands.preset(robot, SHOT_PRESET),
                MechanismCommands.shooterOn(robot),
                waitMilliseconds(SPINUP_DELAY_MS),
                MechanismCommands.feederForMs(robot, FEED_MS, FEED_WALL_TIMEOUT_MS, false),
                MechanismCommands.shooterOff(robot),
                park());
    }

    // PEDRO PATHS — adjacent segments reuse their common pose.
    @Override
    protected Pose parkStartPose() {
        return startPose;
    }

    @Override
    protected Command parkRoute() {
        return follow(follower, pathToPark());
    }

    private Path pathToPark() {
        return Paths.curve(startPose, parkControlPoint, parkPose).linear(startPose, parkPose);
    }
}

package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.autonomous;

import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name = "Alternate-Hold-Park Left", group = "BIOBUZZ V6")
public final class AlternateHoldParkLeft extends BaseAuto {
    // ROUTINE SETTINGS
    private static final long PARTNER_DELAY_MS = 2000;

    // FIELD POSES — inches and degrees in the shared Red-authored field frame.
    private final PoseFactory poses = PoseFactory.degrees();
    private final Pose startPose = poses.of(59.5515, 132.8639, 90);
    private final Pose parkPose = poses.of(11.6995, 121.4234, 0);
    private final Pose parkControlPoint = poses.of(67.8627, 108.3747, 0);

    @Override
    protected Pose startingPose() {
        return startPose;
    }

    @Override
    protected boolean usesMechanisms() {
        return false;
    }

    // MATCH SEQUENCE — Ivy runs these actions from top to bottom.
    @Override
    protected Command buildRoutine() {
        return sequential(waitMilliseconds(PARTNER_DELAY_MS), park());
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

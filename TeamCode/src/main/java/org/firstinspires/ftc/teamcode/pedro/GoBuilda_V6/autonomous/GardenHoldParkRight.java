package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.autonomous;

import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.navigation.FieldLibrary;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings.Destination;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name = "Garden-Hold-Park Right", group = "BIOBUZZ V6")
public final class GardenHoldParkRight extends BaseAuto {
    // ROUTINE SETTINGS
    private static final long PARTNER_DELAY_MS = 2000;
    private static final ParkPolicy PARK_POLICY = new ParkPolicy(25_000, 2, 5);

    // FIELD POSES — inches and degrees in the shared Red-authored field frame.
    // Shared start. Shoot routines also fire their preload from this pose.
    private final Pose startPose = FieldLibrary.require(Destination.START_GARDEN);
    // Share the park endpoint across routines. Keep any approach and curve points local.
    private final Pose parkPose = FieldLibrary.require(Destination.PARK_RIGHT);

    @Override
    protected ParkPolicy parkPolicy() {
        return PARK_POLICY;
    }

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
        return Paths.line(startPose, parkPose).linear(startPose, parkPose);
    }
}

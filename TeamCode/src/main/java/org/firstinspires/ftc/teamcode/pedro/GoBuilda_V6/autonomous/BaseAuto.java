package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.autonomous;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.Constants_GoBuilda;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.core.MatchHandoff;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.core.Robot;

/** Shared FTC lifecycle. Each actual Auto defines its own start, paths and Ivy sequence. */
public abstract class BaseAuto extends OpMode {
    protected Follower follower;
    protected Robot robot;
    private Command routine;
    private boolean started;
    private boolean complete;
    private boolean parking;
    private long startedAt;
    private String stage = "";

    protected abstract Pose startingPose();

    protected abstract Command buildRoutine();

    /** Return the start of the authored parking route for deadline recovery. */
    protected abstract Pose parkStartPose();

    protected abstract Command parkRoute();

    /** A routine owns its cutoff and the pose error it will accept before entering its park route. */
    protected static final class ParkPolicy {
        final long deadlineMs;
        final double positionToleranceIn;
        final double headingToleranceDeg;

        ParkPolicy(long deadlineMs, double positionToleranceIn, double headingToleranceDeg) {
            this.deadlineMs = deadlineMs;
            this.positionToleranceIn = positionToleranceIn;
            this.headingToleranceDeg = headingToleranceDeg;
        }
    }

    protected abstract ParkPolicy parkPolicy();

    /** Override for a routine that only drives, such as park-only. */
    protected boolean usesMechanisms() {
        return true;
    }

    protected V6Settings.ArmPosition startingArmPosition() {
        return V6Settings.ArmPosition.UP;
    }

    @Override
    public final void init() {
        // Ivy is shared across OpModes. Discard commands left by the previous run.
        Scheduler.reset();
        MatchHandoff.beginAuto();
        started = false;
        complete = false;
        parking = false;
        stage = "";
        follower = Constants_GoBuilda.create(hardwareMap);
        Pose start = startingPose();
        follower.setPose(start);
        follower.update();

        // A drive-only routine can run on a chassis with no shooting hardware.
        robot = usesMechanisms() ? new Robot(hardwareMap) : null;
        telemetry.addData("Starting pose", start);
        if (robot != null && !robot.healthy())
            telemetry.addData("Hardware errors", robot.critical());
        if (robot != null && !"NONE".equals(robot.events.recent())) {
            telemetry.addData("Hardware warning", robot.events.recent());
        }
        telemetry.update();
    }

    @Override
    public final void start() {
        if (robot != null) robot.startAuto(startingArmPosition());
        startedAt = System.nanoTime();
        routine = buildRoutine();
        schedule(routine);
        started = true;
    }

    @Override
    public final void loop() {
        // Update localization before evaluating the deadline or advancing commands.
        follower.update();
        if (!complete) {
            Pose parkStart = parkStartPose();
            if (!parking
                    && (System.nanoTime() - startedAt) / 1_000_000L
                            >= parkPolicy().deadlineMs) {
                switchToDeadlinePark(parkStart);
            }
        }
        if (!complete) {
            if (robot != null) robot.update();
            Scheduler.execute();
            if (!Scheduler.isScheduled(routine)) {
                complete = true;
                stopOutputs();
            }
        }
        // Keep measuring after parking until the Driver Station ends Auto.
        MatchHandoff.save(follower.pose());
        reportStatus();
    }

    @Override
    public final void stop() {
        // Cancelling during INIT leaves no handoff from this routine.
        if (started && follower != null) MatchHandoff.save(follower.pose());
        try {
            Scheduler.reset();
        } finally {
            stopOutputs();
        }
    }

    /** Nonblocking delay so localization and other running mechanisms keep updating. */
    protected final Command waitMilliseconds(long durationMs) {
        final long[] began = {0};
        return Command.build()
                .setStart(() -> began[0] = System.nanoTime())
                .setDone(() -> (System.nanoTime() - began[0]) / 1_000_000L >= durationMs);
    }

    protected final Command showStage(String description) {
        return instant(() -> stage = description);
    }

    protected final Command park() {
        return sequential(
                instant(() -> {
                    parking = true;
                    stage = "Park";
                }),
                parkRoute());
    }

    private void switchToDeadlinePark(Pose parkStart) {
        Pose measured = follower.pose();
        if (parkStart == null) {
            stopAtParkDeadline(false);
            return;
        }
        double distance = Math.hypot(measured.x() - parkStart.x(), measured.y() - parkStart.y());
        double headingDelta = measured.heading() - parkStart.heading();
        double headingError = Math.abs(Math.atan2(Math.sin(headingDelta), Math.cos(headingDelta)));
        // Each authored route starts at a specific pose. Never invent a shortcut from mid-field.
        boolean atParkStart =
                distance <= parkPolicy().positionToleranceIn
                        && headingError
                                <= Math.toRadians(parkPolicy().headingToleranceDeg);

        stopAtParkDeadline(atParkStart);
    }

    private void stopAtParkDeadline(boolean atParkStart) {
        try {
            Scheduler.reset();
        } finally {
            stopOutputs();
        }

        if (!atParkStart) {
            stage = "Park cutoff: stopped outside route start";
            complete = true;
            return;
        }
        parking = true;
        // Mark this as parking before scheduling so the next loop cannot restart the cutoff.
        stage = "Park cutoff: parking";
        routine = parkRoute();
        schedule(routine);
    }

    private void stopOutputs() {
        if (robot != null) robot.stop();
        if (follower != null) {
            follower.manual(0, 0, 0);
            follower.update();
        }
    }

    private void reportStatus() {
        telemetry.addData("Auto", complete ? "Complete" : "Running");
        telemetry.addData("Pose", follower.pose());
        telemetry.addData("Elapsed (s)", (System.nanoTime() - startedAt) / 1e9);
        if (!stage.isEmpty()) telemetry.addData("Stage", stage);
        if (follower.currentPath() != null) {
            telemetry.addData("Path distance remaining", follower.distanceToEndpoint());
        }
        if (robot != null && robot.shooter != null) {
            telemetry.addData(
                    "Shooter RPM", "%.0f / %.0f", robot.shooter.actual(), robot.shooter.target());
        }
        if (robot != null && robot.feeder != null) {
            telemetry.addData("Feeder", robot.feeder.state().display);
        }
        telemetry.update();
    }
}

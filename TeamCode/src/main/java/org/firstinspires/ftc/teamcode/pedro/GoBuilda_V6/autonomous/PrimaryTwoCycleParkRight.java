// Disabled for the front-shooter rebuild. Restore this original routine when ready to retune it.
// package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.autonomous;

// import static com.pedropathing.ivy.groups.Groups.sequential;
// import static com.pedropathing.ivy.pedro.PedroCommands.follow;

// import com.pedropathing.api.Paths;
// import com.pedropathing.api.PoseFactory;
// import com.pedropathing.ivy.Command;
// import com.pedropathing.math.Pose;
// import com.pedropathing.paths.Path;
// import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

// import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.commands.MechanismCommands;
// import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;

// @Autonomous(name = "Primary-Shoot-Intake Garden-Shoot-Park Right", group = "BIOBUZZ V6")
// public final class PrimaryTwoCycleParkRight extends BaseAuto {
//     // ROUTINE SETTINGS
//     private static final long PARTNER_DELAY_MS = 2000;
//     private static final long SPINUP_DELAY_MS = V6Settings.Feeder.READY_TIMEOUT_MS;
//     private static final long FEED_WALL_TIMEOUT_MS = V6Settings.Feeder.FEED_WALL_TIMEOUT_MS;
//     private static final V6Settings.Preset FIRST_SHOOTER_PRESET = V6Settings.Preset.NORMAL;
//     private static final V6Settings.Preset SECOND_SHOOTER_PRESET = V6Settings.Preset.NORMAL;
//     private static final long FIRST_FEED_MS = 2800;
//     private static final long SECOND_FEED_MS = 2800;
//     private static final long GARDEN_COLLECTION_WAIT_MS = 2000;

//     // FIELD POSES — inches and degrees in the shared Red-authored field frame.
//     private final PoseFactory poses = PoseFactory.degrees();
//     private final Pose startPose = poses.of(57.8692, 8.1869, 90);
//     private final Pose gardenApproachPose = poses.of(10.2041, 22.3547, 270);
//     private final Pose gardenPickupPose = poses.of(7.7383, 8.0298, 270);
//     private final Pose gardenExitPose = poses.of(10.2079, 22.2037, 270);
//     private final Pose secondShotPose = poses.of(58.4456, 132.6705, 90);
//     private final Pose secondShotControlPoint = poses.of(78.1738, 0.871, 0);
//     private final Pose parkPose = poses.of(11.0076, 92.2988, 0);
//     private final Pose parkControlPoint = poses.of(63.419, 104.9091, 0);

//     @Override
//     protected Pose startingPose() {
//         return startPose;
//     }

//     // MATCH SEQUENCE — Ivy runs these actions from top to bottom.
//     @Override
//     protected Command buildRoutine() {
//         return sequential(
//                 waitMilliseconds(PARTNER_DELAY_MS),
//                 showStage("Shoot preloads"),
//                 shootWithIntake(FIRST_SHOOTER_PRESET, FIRST_FEED_MS),
//                 MechanismCommands.shooterOff(robot),
//                 showStage("Approach garden"),
//                 follow(follower, pathToGardenApproach()),
//                 showStage("Collect in garden"),
//                 MechanismCommands.intakeStart(robot),
//                 follow(follower, pathIntoGarden()),
//                 waitMilliseconds(GARDEN_COLLECTION_WAIT_MS),
//                 showStage("Leave garden"),
//                 follow(follower, pathOutOfGarden()),
//                 MechanismCommands.intakeStop(robot),
//                 showStage("Move to second shot"),
//                 follow(follower, pathToSecondShot()),
//                 showStage("Shoot collected pieces"),
//                 shootWithIntake(SECOND_SHOOTER_PRESET, SECOND_FEED_MS),
//                 MechanismCommands.shooterOff(robot),
//                 park(),
//                 showStage("Complete"));
//     }

//     /** Both volleys use the existing timed spin-up, with the intake running. */
//     private Command shootWithIntake(V6Settings.Preset preset, long feedMs) {
//         return sequential(
//                 MechanismCommands.preset(robot, preset),
//                 MechanismCommands.intakeStart(robot),
//                 MechanismCommands.shooterOn(robot),
//                 waitMilliseconds(SPINUP_DELAY_MS),
//                 MechanismCommands.feederForMs(robot, feedMs, FEED_WALL_TIMEOUT_MS, false),
//                 MechanismCommands.intakeStop(robot));
//     }

//     // PEDRO PATHS — adjacent segments reuse their common pose.
//     private Path pathToGardenApproach() {
//         return Paths.line(startPose, gardenApproachPose).linear(startPose, gardenApproachPose);
//     }

//     private Path pathIntoGarden() {
//         return Paths.line(gardenApproachPose, gardenPickupPose).constant(gardenPickupPose);
//     }

//     private Path pathOutOfGarden() {
//         return Paths.line(gardenPickupPose, gardenExitPose).constant(gardenExitPose);
//     }

//     private Path pathToSecondShot() {
//         return Paths.curve(gardenExitPose, secondShotControlPoint, secondShotPose)
//                 .linear(gardenExitPose, secondShotPose);
//     }

//     @Override
//     protected Pose parkStartPose() {
//         return secondShotPose;
//     }

//     @Override
//     protected Command parkRoute() {
//         return follow(follower, pathToPark());
//     }

//     private Path pathToPark() {
//         return Paths.curve(secondShotPose, parkControlPoint, parkPose)
//                 .linear(secondShotPose, parkPose);
//     }
// }

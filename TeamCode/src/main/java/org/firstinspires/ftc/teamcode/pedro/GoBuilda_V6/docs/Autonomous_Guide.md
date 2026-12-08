# GoBuilda V6 — Autonomous Development Guide

V6 uses Pedro paths and Ivy commands. The intended workflow is **write a routine in Java, test it repeatedly, and keep it separate from competition TeleOp**.

## Main files

| File | Role |
|---|---|
| `navigation/FieldLibrary.java` | Named Red-authored poses in inches/degrees |
| `autonomous/GardenHoldParkLeft.java` | Working drive-only example to copy |
| `commands/MechanismCommands.java` | Reusable shooter, feeder and other mechanism actions |
| `Constants_GoBuilda.java` | Pedro follower and localization calibration |
| `config/V6Settings.java` | Shooter and fallback settings |

## Prepare field poses

1. Measure the robot's **center position and orientation** for every relevant target; note the robot's size and field obstacles.
2. Add named poses in `FieldLibrary.at()`. Frame: **Red-authored**, X/Y inches, heading degrees, `0°` along +X, `90°` along +Y.
3. Configure `START_PRIMARY`, `START_ALTERNATE`, `START_GARDEN`, and `START_FLOWER` individually. They are **starts**, not park destinations.
4. Check the opposite alliance by placing the robot at the equivalent physical start and checking orientation and route behavior.
5. Do not run an unconfigured destination; the library is designed to report it and stay put.

## Create a park-only Auto

1. Copy [GardenHoldParkLeft.java](../autonomous/GardenHoldParkLeft.java) to a new class in the same package. Give the class and its Driver Station annotation unique names.
2. Enter measured start and park poses. Return the start from both `startingPose()` and `parkStartPose()` when the route begins at the robot's starting pose.
3. Keep `usesMechanisms()` false for drive-only testing. Return the Pedro follow command from `parkRoute()`, then call `park()` in the routine so the cutoff knows when parking begins.
4. Verify travel direction and final heading in a clear test space. The [Tutorial Guide](Tutorial_Guide.md) contains a complete example.

## Add shooting to the route

Use [PrimaryShootParkRight.java](../autonomous/PrimaryShootParkRight.java) as
the shoot-and-park reference. For a shot away from the start, return the shot
pose from `parkStartPose()`, and build the park path from there. Enable
mechanisms, run the shooter with the tested timed spin-up, release pieces
with a bounded shot command, stop the shooter, and call `park()`.

## Path rules

- `Paths.line(start, end)` makes a straight segment. `Paths.curve(start, controlPoint, end)` uses a control point to bend a segment.
- `.linear(start, end)` interpolates heading across the segment.
- The endpoint of one segment must match the start of the next. Avoid jumps in pose.
- A straight line does **not** avoid field structures or other robots. Choose and test clearances explicitly.
- `sequential(...)` runs actions in order; `parallel(...)` runs them together. Explicitly consider timeouts and unfinished commands.

## Auto acceptance checklist

- [ ] Starts at the measured physical position and heading.
- [ ] Reaches every target without scraping obstacles.
- [ ] Feeds only when ready and completes or safely times out.
- [ ] Parks within the intended time and footprint.
- [ ] Repeats successfully over multiple runs and practical battery conditions.
- [ ] Handoff to COMP TeleOp displays `AUTO HANDOFF` and controls remain correct.
- [ ] Stopping Auto early has been tested; TeleOp fallback is safe.
- [ ] Both alliance placements have been explicitly verified.

## Match selection and the 25-second cutoff

Choose Primary or Alternate Shoot-Park for one volley and a park. Two-Cycle
adds garden collection and a second volley. Confirm the starting pose and
park side before Play.

Every routine checks V6Settings.Autonomous.PARK_DEADLINE_MS before starting
its park route. At 25 seconds, if parking has yet to start, Auto ends the
current action and stops the mechanisms. It starts the authored park route
only within the configured position and heading window at the route start.
Otherwise it stops in place and reports why. Parking already underway
continues. Measure park travel before relying on a five-second reserve.

In restrictor-only mode the existing timed shot window opens the positional
gate and runs the intake after the spin-up wait. The gate closes and the shot intake stops when that window ends or Auto stops. A configured CR feeder uses its existing timed Auto sequence.
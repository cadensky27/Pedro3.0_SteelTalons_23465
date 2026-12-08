# BIOBUZZ GoBuilda V6 — Documentation

This documentation accompanies the 2026–27 FTC BIOBUZZ goBILDA mecanum robot. V6 uses a subsystem-based FTC Java structure, Pedro Pathing and goBILDA Pinpoint for navigation, a flywheel shooter, intake with side rollers, and a positional shot restrictor or CR feeder wheel.

## Start here

| Document | Use it for |
|---|---|
| [Controls Guide](Controls_Guide.md) | Competition single-driver and two-driver controls |
| [Wiring Reference](Wiring_Reference.md) | Motor, servo, sensor names and physical port assignments |
| [Tutorial Guide](Tutorial_Guide.md) | Coding examples, adding controls, and building a new Auto |
| [Settings Reference](Settings_Reference.md) | Where configuration values live and how to change them safely |
| [Tuning Guide](Tuning_Guide.md) | Repeatable drive, localization, shooter and feeder tuning |
| [Autonomous Guide](Autonomous_Guide.md) | Field poses, paths, Ivy commands and Auto test procedure |
| [Troubleshooting Guide](Troubleshooting_Guide.md) | Symptom-based diagnosis and rollback |
| [System Architecture](System_Architecture.md) | How OpModes, bindings, subsystems and navigation interact |
| [Pre-Competition Checklist](PreCompetition_Checklist.md) | Tasks 1–2 days before competition |
| [Changelog](CHANGELOG.md) | Documented V6 design decisions and future changes |

## Where to make common changes

| I want to… | Open |
|---|---|
| Remap a button or change hold, press or toggle | [BaseTeleOp.java](../teleop/BaseTeleOp.java), Controls section |
| Change a shortcut destination or its coordinates | [BaseTeleOp.java](../teleop/BaseTeleOp.java) for the assignment, [FieldLibrary.java](../navigation/FieldLibrary.java) for the pose |
| Change a hardware name, shooter preset, or park cutoff or optional accessory flags | [V6Settings.java](../config/V6Settings.java) |
| Choose a simpler Auto or edit a route | [Autonomous Guide](Autonomous_Guide.md) |

## First use

1. Check hardware names against [Wiring Reference](Wiring_Reference.md).
2. Confirm Pedro and Pinpoint calibration, physical directions, and a known starting heading.
3. Verify the shooter and feeder with the mechanism tuner before shooting game pieces.
4. Measure and enter real field coordinates. Library placeholders are **not safe destinations**.
5. Test the selected Auto repeatedly, then test Auto-to-TeleOp handoff.
6. Run both COMP layouts and the [Pre-Competition Checklist](PreCompetition_Checklist.md).

## Source-of-truth note

Use the source from the deployed revision for exact defaults, hardware names, and control behavior. Check the guides against that revision before changing the robot configuration.

## Robot hardware names

`frontLeft`, `frontRight`, `backLeft`, `backRight`, `mainIntake`, `leftSideRoller`, `rightSideRoller`, `flywheel`, `pusher`, `pinpoint`.

## Editing workflow

Commit or copy a known-good version, change one feature, build, test the affected subsystem, test COMP interaction, and only then update the changelog.

# BIOBUZZ — Wiring Reference (GoBuilda V6)

## Currently Used Hardware

Use the [competition wiring diagram](Wiring_Reference_Image.png) and verify installed connections against the [as-built worksheet](As_Built_Worksheet.md).

| Component | Hub | Port | Configuration Name |
|---|---|---|---|
| Front Left Drive | Control Hub | Motor 0 / Encoder 0 | `frontLeft` |
| Front Right Drive | Control Hub | Motor 1 / Encoder 1 | `frontRight` |
| Back Left Drive | Control Hub | Motor 2 / Encoder 2 | `backLeft` |
| Back Right Drive | Control Hub | Motor 3 / Encoder 3 | `backRight` |
| Main Intake | Expansion Hub | Motor 0 / Encoder 0 | `mainIntake` |
| Shooter | Expansion Hub | Motor 1 / Encoder 1 | `flywheel` |
| Shot restrictor | Control Hub | Servo 0 (positional) | `shotRestrictor` |
| goBILDA Pinpoint | Control Hub | I²C 0 | `pinpoint` |

## Optional Accessories

| Component | Hub | Port | Configuration Name |
|---|---|---|---|
| CR feeder | Control Hub | Servo 2 (CR) | `pusher` |
| Side rollers (optional pair) | Available hub ports | Assign two unused servo outputs | `leftSideRoller`, `rightSideRoller` |
| Left Flower Arm (Servo 1) | Control Hub | Servo 0 | `leftFlowerArm` |
| Right Flower Arm (Servo 2) | Control Hub | Servo 2 | `rightFlowerArm` |
| Sorting Gate (Servo 1) | Control Hub | Servo 0 | `sorterLeft` |
| Shot Restrictor (Servo 2) | Control Hub | Servo 2 | `shotRestrictor` |

The competition robot has no side rollers. Each physical port can have one device. Port 0 is reserved for the shot restrictor when installed, and port 2 is reserved when the optional feeder is installed. Move conflicting optional accessories to unused ports.

## Restrictor-only setup

Configure shotRestrictor as a positional Servo. Select Hardware.FEEDER_MODE in V6Settings. GATE_ONLY is the default and ignores the CR feeder mapping. GATE_AND_CR_FEEDER requires both devices, and CR_FEEDER_ONLY requires pusher on servo 2. Set distinct
SHOOT_GATE_CLOSED and SHOOT_GATE_OPEN positions in V6Settings.Accessories after
measuring the actual linkage. Both source defaults are 0.5, so competition
code reports a setup error and leaves the restrictor inactive until calibrated.
Use Standalone V6 Servo Calibration on Control Hub servo port 0. Play commands 0.00. Use D-pad up/down to tune and check
clearance before arming. See [Tutorial Guide](Tutorial_Guide.md) for switching between hardware setups.

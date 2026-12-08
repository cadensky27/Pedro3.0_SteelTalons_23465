# BIOBUZZ GoBuilda V6 — Driver Controls Guide

Competition controls for either shooting mechanism. RT is the shot-release control in both setups.

## Controller basics

- **Hold:** the action runs only while the control stays held.
- **Press:** the action happens once when pressed.
- **Toggle:** each press switches a feature between states.
- **L3 / R3:** press the left / right joystick inward.
- **Share / Options:** modifier buttons used together with another control.
- **Gamepad 1 (G1):** driver controller. **Gamepad 2 (G2):** operator controller in two-driver mode.

The single-driver and two-driver layouts are **different**. Check which TeleOp is selected before a match.

## COMP Single Driver — Gamepad 1

### Driving and navigation

| Control | Action | What to know |
|---|---|---|
| Left stick | Drive/strafe | Move the robot forward, backward, and sideways with the mecanum drivetrain. |
| Right stick | Rotate | Turn the robot. Manual stick input also cancels an active BASIC navigation request. |
| L3 — press | Toggle slow mode | Switch between normal and reduced-speed driving for careful alignment. |
| D-pad Down | BASIC → Shoot 1 | Request the first saved shooting destination. |
| D-pad Right | BASIC → Shoot 2 | Request the second saved shooting destination. |
| D-pad Left | BASIC → Garden | Request the saved Garden destination. |
| D-pad Up | BASIC → Loading | Request the saved Loading destination. |
| Options + R3 — hold 750 ms | Switch field-centric / robot-centric | Hold both long enough to change the driving reference. Field-centric depends on the robot's pose estimate. |

### Intake, shooter, and shot restrictor

| Control | Action | What to know |
|---|---|---|
| LT — hold | Intake | Runs intake while held; linked side rollers operate with the intake. |
| LB — hold | Outtake | Reverses intake while held to eject or clear game pieces. |
| RB — press | Toggle shooter | One press starts the flywheel; another switches it off. |
| RT — hold | Release shots | Positional gate opens and intake runs, or the CR feeder wheel runs. See the hardware table below. |
| A | Unassigned | Feeder reverse is available in legacy mode. |
| Y — hold 500 ms | Full system reverse | Emergency/jam-clearing sequence for the mechanism system. Waits for the flywheel to slow; stops when released. |
| B — press | Cycle RPM preset | Repeated presses select **NORMAL → CLOSE → ANGLED → NORMAL**. |
| Share + D-pad Up / Down | +25 / −25 RPM | Temporarily increase or decrease the selected target RPM in 25-RPM steps. |
| Share + D-pad Left / Right | −10 / +10 RPM | Make finer 10-RPM adjustments to the selected target. |
| Options + X | Unassigned | RPM recovery toggle is available in legacy mode. |
| X alone | Unassigned | Available for a future custom control. |

## COMP Two Driver

### Gamepad 1 — Driver

| Control | Action | What to know |
|---|---|---|
| Left stick | Drive/strafe | Forward, backward, and sideways mecanum translation. |
| Right stick | Rotate | Turn; moving the sticks cancels BASIC navigation. |
| RT — hold | Intake | Runs the intake and linked side rollers while held. |
| LT — hold | Outtake | Reverses the intake while held. |
| LB — press | Toggle slow mode | Useful for lining up at a goal or loading area. |
| A — press | BASIC → Shoot 1 | Navigate to the first saved shooting position. |
| B — press | BASIC → Shoot 2 | Navigate to the second saved shooting position. |
| X — press | BASIC → Garden | Navigate to the saved Garden position. |
| Y — press | BASIC → Loading | Navigate to the saved Loading position. |
| RB — press | Signal “lined up” | Sends **two rumble pulses on Gamepad 2** to tell the operator the driver is ready. Does not fire automatically. |
| Options + R3 — hold 750 ms | Field-centric / robot-centric | Switch how movement directions relate to the field or robot. |

### Gamepad 2 — Operator

| Control | Action | What to know |
|---|---|---|
| LT — hold | Run shooter | Keeps the flywheel requested while the trigger is held. Unlike single-driver RB, this is **not a toggle**. |
| RT — hold | Release shots | Positional gate opens and intake runs, or the CR feeder wheel runs. See the hardware table below. |
| RB | Unassigned | Feeder reverse is available in legacy mode. |
| B — press | CLOSE RPM preset | Select the close-range flywheel target. |
| X — press | NORMAL RPM preset | Select the standard flywheel target. |
| Y — press | ANGLED RPM preset | Select the angled-shot flywheel target. |
| D-pad Up — press | Unassigned | RPM recovery toggle is available in legacy mode. |
| D-pad Down — hold 500 ms | Full system reverse | Overrides shooter/restrictor/intake requests after a deliberate half-second hold; release to end. |
| D-pad Left / Right | −5 / +5 RPM | Make small live adjustments to the selected shooter target. |
| A | Unassigned | Reserved for a future custom mechanism action. |
| Share + face buttons | Unassigned | Reserved for future optional accessories. |

## What happens during common situations

### Shooting normally

1. Select the correct **CLOSE**, **NORMAL**, or **ANGLED** preset.
2. Run the shooter: **RB toggle on** in single-driver, or **hold G2 LT** in two-driver.
3. Wait for the flywheel's ready indication. The shooter-ready rumble is **one pulse**.
4. Hold RT on the shooter control gamepad to release shots. In two-driver mode G2 must also hold LT. Release RT to stop shot release.

### Clearing a jam

- Use intake reverse for an intake-only jam. The restrictor closes when full reverse takes over.
- For a broader jam, **hold Y** (single-driver) or **G2 D-pad Down** (two-driver) for **500 ms**. The full reverse sequence waits for the flywheel to slow and overrides competing requests.
- Release the reverse control to stop reversing. **Reissue any desired forward, shot-release, or shooter commands afterward**; do not assume the previous requests resume automatically.

### Idle position hold

With a starting pose available, releasing the drive sticks lets Pedro wait for
the robot to settle and hold its position and heading. Move a stick outside
its normal drive deadzone to take back control. BASIC owns the drivetrain
during a navigation move and uses its normal cancellation threshold. The
Driver Station shows whether idle hold is enabled and the current Pedro mode.

To turn off idle hold for both competition layouts, set
Drive.IDLE_HOLD_ENABLED to false in V6Settings.java.

### Using BASIC navigation

- A navigation button commands the robot toward a **saved** destination, with a straight-line route and heading interpolation.
- Moving the driving sticks cancels navigation and returns control to the driver.
- The robot uses its pose from Auto or its configured fallback. **Verify odometry, heading, and saved destinations before trusting autonomous movement.** BASIC navigation is not obstacle detection or automatic avoidance of other robots.

### Understanding rumble signals

| Signal | Meaning |
|---|---|
| One pulse | Shooter has reached its ready condition. |
| Two pulses on G2 | G1 driver manually signaled “lined up.” It does **not** mean the shooter is ready or automatically trigger a shot. |

## What RT does with each shooting mechanism

| Hardware configuration | RT while shooter is enabled | Intake |
|---|---|---|
| Positional shot gate, no CR feeder | Opens the gate until RT or shooter is released. Outtake or jam clear closes it. | Runs forward automatically during release. Manual intake still collects. |
| CR tubing wheel without a positional gate | Requests the feeder wheel with the original initial RPM-ready interlock. | Hold the normal intake control when you need it. |
| CR wheel with optional positional gate | Uses the original feeder sequence, including its gate-opening delay. | Hold the normal intake control when you need it. |

With a CR feeder installed, hold A in single-driver or G2 RB in two-driver
for feeder reverse. Options + X in single-driver or G2 D-pad Up in two-driver
toggles feeder RPM recovery. These controls have no action in gate-only mode.
See [Tutorial Guide](Tutorial_Guide.md) to change hardware.

## Quick reminders

- **Single-driver intake:** LT forward / LB reverse. **Two-driver G1 intake:** RT forward / LT reverse.
- **Single-driver shooter:** RB toggles. **Two-driver G2 shooter:** LT must be held.
- **Single-driver navigation:** D-pad. **Two-driver G1 navigation:** A/B/X/Y.
- **Single-driver RPM:** B cycles presets; Share + D-pad trims. **Two-driver G2 RPM:** B/X/Y choose presets; D-pad Left/Right trims.
- All button mappings here come from the provided V6 tutorial. Verify with the selected deployed TeleOp if the code has been modified since that tutorial was written.

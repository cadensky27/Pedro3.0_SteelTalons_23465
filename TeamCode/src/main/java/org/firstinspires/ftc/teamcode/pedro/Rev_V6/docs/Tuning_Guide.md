# REV tuning
- Run **REV Standalone V6 Drive Motor Test** and **REV V6 Pinpoint Validation** for wheel direction and odometry.
- Run **REV Standalone V6 Intake Feeder Check** for intake and CR feeder direction.
- Run **REV V6 Shooter + Feeder Tuner** for shooter velocity. Hold LT for spin and RT as well to feed. Use D-pad up/down to pick a setting, left/right to adjust, and Y to toggle recovery. Copy measured values into REV V6Settings.
- REV starts with normal/close/angled presets of 2750/2500/3000 RPM and legacy PIDF 48/0/0/14. Use telemetry to verify actual performance.
- In V6Settings.Accessories, set ARM_LEFT_UP, ARM_LEFT_DOWN, ARM_RIGHT_UP and ARM_RIGHT_DOWN using unloaded linkage checks and small changes. The default .5 placeholders suppress commands until each servo has distinct, valid endpoints.
- In V6Settings, DRIVE field-centric and shooter RPM interlock default off. Configure these through Drive.FIELD_CENTRIC_ENABLED and Shooter.RPM_INTERLOCK_ENABLED. Hardware.FLOWER_ARM defaults on. Feedback controls rumble power, duration and individual cues.

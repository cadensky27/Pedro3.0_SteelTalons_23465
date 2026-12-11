# REV software architecture
Competition TeleOps share BaseTeleOp. The binding layer translates controller inputs, DriveControl shapes commands and arbitrates between driver input, Navigator and idle hold, and Robot owns hardware subsystem lifecycles.

The rear-shooting REV FieldLibrary supplies named start, shot and park poses. Auto routines own their individual policy and routes. REV has its own match handoff and settings. Constants_REV supplies the legacy REV drive and Pinpoint calibration. SDK robot-centric drive is available if Pedro cannot initialize.

The intake uses a DC motor. The feeder uses a CR servo. The flywheel uses encoder velocity control. FlowerArmSubsystem applies independently calibrated left/right targets as a pair.

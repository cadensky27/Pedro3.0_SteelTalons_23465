package org.firstinspires.ftc.teamcode.pedro.Rev_V6.config;

import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * Centralized, human-editable configuration for the BIOBUZZ V6 robot.
 *
 * <p>Change these values rather than scattering numbers across TeleOp and subsystems. Hardware-map
 * strings and tested tuning values originate from the legacy V4. Servo endpoints are UNCALIBRATED
 * until measured on the physical robot.
 *
 * <p>These fields are intentionally not dashboard-adjustable during competition. After testing a
 * value in a standalone tuner, copy it here and redeploy.
 */
public final class V6Settings {
    private V6Settings() {}

    public enum Preset {
        NORMAL,
        CLOSE,
        ANGLED
    }

    public enum ArmPosition {
        UP,

        DOWN
    }

    public enum Destination {
        SHOOT_1,
        SHOOT_2,
        GARDEN,
        LOADING,
        PARK_LEFT,
        PARK_RIGHT,
        START_PRIMARY,
        START_ALTERNATE,
        START_GARDEN,
        START_FLOWER,
        FLOWER_1,
        FLOWER_2,
        FLOWER_3,
        FLOWER_4,
        ANGLED_SHOT_1,
        ANGLED_SHOT_2
    }

    /**
     * Installed hardware and optional accessory switches. All strings must exactly match the REV
     * Robot Configuration. Disabled optional hardware is not mapped.
     */
    public static final class Hardware {
        public static String FRONT_LEFT = "frontLeft";
        public static String FRONT_RIGHT = "frontRight";
        public static String BACK_LEFT = "backLeft";
        public static String BACK_RIGHT = "backRight";
        public static DcMotorSimple.Direction FRONT_LEFT_DIRECTION = DcMotorSimple.Direction.REVERSE;
        public static DcMotorSimple.Direction FRONT_RIGHT_DIRECTION = DcMotorSimple.Direction.FORWARD;
        public static DcMotorSimple.Direction BACK_LEFT_DIRECTION = DcMotorSimple.Direction.REVERSE;
        public static DcMotorSimple.Direction BACK_RIGHT_DIRECTION = DcMotorSimple.Direction.FORWARD;
        /** Hardware-map name of the main intake DC motor. */
        public static String INTAKE = "mainIntake";
        public static DcMotorSimple.Direction INTAKE_DIRECTION = DcMotorSimple.Direction.FORWARD;

        /** Hardware-map name of the 6000-RPM flywheel DC motor. */
        public static String SHOOTER = "flywheel";

        /** Hardware-map name of the horizontal CR-servo feeder (legacy name retained). */
        public static String FEEDER = "pusher";

        /** Hardware-map name of the goBilda Pinpoint odometry device. */
        public static String PINPOINT = "pinpoint";

        /** Left positional flower-arm servo name. */
        public static String ARM_LEFT = "leftFlowerArm";

        /** Right positional flower-arm servo name. */
        public static String ARM_RIGHT = "rightFlowerArm";

        // VERIFY sorterLeft: former 2-servo system

        /** Enable both positional flower arms. Endpoint validation still applies. */
        public static boolean FLOWER_ARM = true;

    }

    /** Intake motor power calibration. */
    public static final class Intake {
        /** Main intake forward motor power, normally +1.0. */
        public static double FORWARD = 1;

        /** Main intake reverse motor power, normally -1.0. */
        public static double REVERSE = -1;

    }

    /**
     * Flywheel speed, PIDF, readiness, and feed safety. RPM means shaft revolutions per minute.
     * These are calibration starting points, not guaranteed competition values.
     */
    public static final class Shooter {
        /** Default long-range/normal shooting target, RPM. */
        public static double NORMAL_RPM = 2750;

        /** Close-distance shot target, RPM. */
        public static double CLOSE_RPM = 2500;

        /** Angled-shot target, RPM. */
        public static double ANGLED_RPM = 3000;

        /** FTC SDK velocity PIDF proportional gain; tune on actual motor. */
        public static double P = 48;

        /** FTC SDK velocity PIDF integral gain. */
        public static double I = 0;

        /** FTC SDK velocity PIDF derivative gain. */
        public static double D = 0;

        /** FTC SDK velocity PIDF feedforward gain. */
        public static double F = 14;

        /** Motor encoder ticks per motor shaft revolution (check 28 empirically). */
        public static double TICKS_PER_REV = 28;

        /** Physical shooter shaft revolutions per motor revolution (1.0 = direct drive). */
        public static double GEAR_RATIO = 1;

        /** Whether the flywheel motor direction is reversed. */
        public static boolean REVERSED = false;

        /** Default TeleOp pause-and-recover behavior after initial readiness. */
        public static boolean RECOVERY_ENABLED = true;
        public static boolean RPM_INTERLOCK_ENABLED = false;

        /** Allow the layout-specific in-match RPM trim buttons. */
        public static boolean RPM_ADJUST_ENABLED = true;

        /** Enable shooter feedforward voltage scaling; confirm no double compensation. */
        public static boolean VOLTAGE_F_COMP = true;

        /** Permitted deviation ±RPM around the requested target for initial readiness. */
        public static double READY_TOL_RPM = 75;

        /** Drop below target RPM that pauses an active volley. */
        public static double ACTIVE_MIN_RPM = 2600;

        /** Maximum RPM shortfall allowed during recovery before resuming. */
        public static double RECOVER_RPM = 2800;

        /** Software upper bound on manual RPM target requests. */
        public static double MAX_RPM = 6000;

        /** Required continuous time inside ready band before first feed. */
        public static long READY_STABLE_MS = 250;

        /** Required continuous recovery time before paused feeding resumes. */
        public static long RECOVER_STABLE_MS = 150;

        /** Reference voltage for optional shooter feedforward scaling. */
        public static double NOMINAL_VOLTS = 12;

        /** Maximum allowed voltage compensation multiplier for feedforward. */
        public static double MAX_F_SCALE = 1.25;
    }

    /** CR-servo feeder power and nonblocking Auto timeouts. */
    public static final class Feeder {
        /** Forward CR-servo feeder power. */
        public static double POWER = 1;

        /** Reduced reverse CR-servo power for clearing jams. */
        public static double REVERSE_POWER = -.35;

        /** Maximum wait for shooter readiness in timed autonomous actions. */
        public static long READY_TIMEOUT_MS = 3500;

        /** Overall wall-clock cutoff protecting timed auto feed commands. */
        public static long FEED_WALL_TIMEOUT_MS = 6000;
    }

    /**
     * Uncalibrated positional-servo endpoints. Values range from 0.0 to 1.0. Calibrate both servos with the linkage unloaded.
     */
    public static final class Accessories {
        // Matching endpoints are placeholders and suppress arm commands.
        /** Left arm servo position with arm fully retracted. */
        public static double ARM_LEFT_UP = .5;

        /** Left arm servo position fully lowered for collecting flowers. */
        public static double ARM_LEFT_DOWN = .5;

        /** Right arm servo position with arm fully retracted. */
        public static double ARM_RIGHT_UP = .5;

        /** Right arm servo position fully lowered for collecting flowers. */
        public static double ARM_RIGHT_DOWN = .5;

        /** Shooter restrictor servo open position. */

        /** Shooter restrictor servo closed position. */

        /** Flower-arm startup position commanded at PLAY. */
        public static ArmPosition ARM_START = ArmPosition.UP;

    }

    /** Driver feel, independent of the current field pose. */
    public static final class Drive {
        /** Start in field-centric mode when a pose is available. */
        public static boolean FIELD_CENTRIC_ENABLED = false;
        public static boolean PEDRO_ENABLED = true;

        /** Hold the settled pose when all driver sticks return to their deadzones. */
        public static boolean IDLE_HOLD_ENABLED = false;

        /** Driver-perspective trim in degrees for the shared Red-authored frame. */
        public static double DRIVER_OFFSET_DEG = 0;

        /** Max stick command multiplier at normal and slow speed, respectively. */
        public static double FAST = 1;

        public static double SLOW = .4;

        /** Ignore small stick motion at rest. */
        public static double DEADZONE = .07;

        /** Stick shaping blend: 0 = linear, 1 = cubic. */
        public static double CUBIC_BLEND = .35;

        /** Stick input above this level cancels a Navigator move. */
        public static double NAV_CANCEL_DEADZONE = .23;

        /** Deliberate fallback mode chord hold, milliseconds. */
        public static long CHORD_MS = 750;
    }

    /** BASIC uses a straight Pedro path and checks both position and heading. */
    public static final class Navigation {
        /** Pose to use when TeleOp starts without a measured Auto handoff. */
        public static Destination FALLBACK_START_POSE = Destination.START_PRIMARY;

        public static boolean ENABLE = true;
        public static boolean TRUST_FALLBACK_POSITION_FOR_NAV = false;

        /** Timeout and required arrival stability, in milliseconds. */
        public static long BASIC_TIMEOUT_MS = 5000;

        public static long ARRIVAL_STABLE_MS = 150;

        /** Arrival tolerances in inches and degrees. */
        public static double BASIC_POS_TOL = 2;

        public static double BASIC_HEAD_TOL_DEG = 5;
    }

    /** Distinct gamepad cues. Intensities range from 0 to 1. */
    public static final class Feedback {
        public static double POWER = .7;
        public static int READY_MS = 180;
        public static int NAV_SUCCESS_MS = 200;
        public static int NAV_FAILURE_MS = 400;
        public static int MODE_MS = 130;
        public static boolean READY = true;
        public static boolean NAV_SUCCESS = true;
        public static boolean NAV_FAILURE = true;
        public static boolean MODE = true;
    }

    /** Compact match display, or expanded pit diagnostics with one setting. */
    public static final class Telemetry {
        public static boolean SHOW_TELEOP_DIAGNOSTICS = false;
        public static long REFRESH_MS = 150;
        public static int HISTORY = 50;
    }
}

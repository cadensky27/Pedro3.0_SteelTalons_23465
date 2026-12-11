package org.firstinspires.ftc.teamcode.pedro.Rev_V6.teleop;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;

import org.firstinspires.ftc.teamcode.pedro.Rev_V6.config.V6Settings;

/** Shapes driver sticks and hands their result to Pedro's mecanum drive. */
public final class DriveControl {
    private final Follower follower;
    private boolean slow;
    private boolean fieldCentric = V6Settings.Drive.FIELD_CENTRIC_ENABLED;

    public DriveControl(Follower follower) {
        this.follower = follower;
    }

    public void setSlow(boolean slow) {
        this.slow = slow;
    }

    public boolean slow() {
        return slow;
    }

    public boolean forceRobotCentric() {
        boolean changed = fieldCentric;
        fieldCentric = false;
        return changed;
    }

    public boolean fieldCentric(boolean poseAvailable) {
        return fieldCentric && poseAvailable;
    }

    public boolean idleHoldEnabled(boolean poseAvailable) {
        return V6Settings.Drive.IDLE_HOLD_ENABLED && poseAvailable;
    }

    public void manual(double forward, double strafe, double turn, boolean poseAvailable) {
        forward = shape(forward);
        strafe = shape(strafe);
        turn = shape(turn);

        // Any input outside our deadzone must override hold, even in slow mode.
        if (idleHoldEnabled(poseAvailable) && forward == 0 && strafe == 0 && turn == 0) {
            // Pedro waits for the robot to settle, then holds the measured position and heading.
            ManualDrive.driveOrHold(follower, 0, 0, 0);
            return;
        }

        // Apply speed scaling after deciding whether stick input has ended the hold.
        double scale = slow ? V6Settings.Drive.SLOW : V6Settings.Drive.FAST;
        forward *= scale;
        strafe *= scale;
        turn *= scale;
        if (fieldCentric(poseAvailable)) {
            double heading =
                    follower.pose().heading() + Math.toRadians(V6Settings.Drive.DRIVER_OFFSET_DEG);
            follower.manual(ManualDrive.fieldCentric(forward, strafe, turn, heading));
        } else {
            follower.manual(forward, strafe, turn);
        }
    }

    static double shape(double input) {
        if (Math.abs(input) < V6Settings.Drive.DEADZONE) {
            return 0;
        }
        double blend = V6Settings.Drive.CUBIC_BLEND;
        return (1 - blend) * input + blend * input * input * input;
    }
}

package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.teleop;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.config.V6Settings;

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

    public void toggleFieldCentric() {
        fieldCentric = !fieldCentric;
    }

    public boolean fieldCentric(boolean poseAvailable) {
        return fieldCentric && poseAvailable;
    }

    public void manual(double forward, double strafe, double turn, boolean poseAvailable) {
        double scale = slow ? V6Settings.Drive.SLOW : V6Settings.Drive.FAST;
        forward = shape(forward) * scale;
        strafe = shape(strafe) * scale;
        turn = shape(turn) * scale;
        if (fieldCentric(poseAvailable)) {
            double heading =
                    follower.pose().heading()
                            + Math.toRadians(V6Settings.Drive.DRIVER_OFFSET_DEG);
            follower.manual(ManualDrive.fieldCentric(forward, strafe, turn, heading));
        } else {
            follower.manual(forward, strafe, turn);
        }
    }

    private static double shape(double input) {
        if (Math.abs(input) < V6Settings.Drive.DEADZONE) {
            return 0;
        }
        double blend = V6Settings.Drive.CUBIC_BLEND;
        return (1 - blend) * input + blend * input * input * input;
    }
}

package org.firstinspires.ftc.teamcode.pedro.Rev_V6.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "REV COMP V6 -- Single Driver", group = "REV BIOBUZZ V6")
public final class CompetitionSingleDriver extends BaseTeleOp {
    @Override
    protected boolean twoDrivers() {
        return false;
    }
}

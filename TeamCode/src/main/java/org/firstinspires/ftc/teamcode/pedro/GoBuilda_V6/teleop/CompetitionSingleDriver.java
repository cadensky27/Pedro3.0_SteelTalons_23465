package org.firstinspires.ftc.teamcode.pedro.GoBuilda_V6.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "V6 COMP - Single Driver", group = "BIOBUZZ V6")
public final class CompetitionSingleDriver extends BaseTeleOp {
    @Override
    protected boolean twoDrivers() {
        return false;
    }
}

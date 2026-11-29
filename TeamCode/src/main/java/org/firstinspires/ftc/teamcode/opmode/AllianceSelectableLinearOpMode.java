package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.common.Bot;

/** Linear opmode base class that lets the driver select the robot alliance during init. */
public abstract class AllianceSelectableLinearOpMode extends LinearOpMode {
    protected final Bot.Alliance selectAlliance() {
        Bot.Alliance alliance = Bot.Alliance.BLUE;

        while (!isStarted() && !isStopRequested()) {
            if (gamepad1.dpadLeftWasPressed()) {
                alliance = Bot.Alliance.RED;
            } else if (gamepad1.dpadRightWasPressed()) {
                alliance = Bot.Alliance.BLUE;
            }

            telemetry.addLine("Select alliance: D-pad left = Red | D-pad right = Blue");
            telemetry.addData("Alliance", alliance);
            telemetry.update();
            idle();
        }

        return alliance;
    }
}

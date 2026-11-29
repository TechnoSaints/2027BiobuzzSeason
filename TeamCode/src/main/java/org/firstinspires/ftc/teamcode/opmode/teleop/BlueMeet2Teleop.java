package org.firstinspires.ftc.teamcode.opmode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.common.Bot;

@TeleOp(name = "Meet2Teleop Blue", group = "TeleOp")
public class BlueMeet2Teleop extends Meet2TeleopBase {
    @Override
    protected Bot.Alliance getAlliance() {
        return Bot.Alliance.BLUE;
    }
}

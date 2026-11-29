package org.firstinspires.ftc.teamcode.opmode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.common.Bot;

@Autonomous(name = "OneTip Red", group = "Auto")
public class RedOneTip extends OneTipBase {
    @Override
    protected Bot.Alliance getAlliance() {
        return Bot.Alliance.RED;
    }
}

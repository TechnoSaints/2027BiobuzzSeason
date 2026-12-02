package org.firstinspires.ftc.teamcode.opmode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.common.Bot;

@Autonomous(name = "OneTip Blue", group = "Auto")
public class BlueOneTip extends OneTipBase {
    @Override
    protected Bot.Alliance getAlliance() {
        return Bot.Alliance.BLUE;
    }
}

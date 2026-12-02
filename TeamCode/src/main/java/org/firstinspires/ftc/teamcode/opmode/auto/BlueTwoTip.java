package org.firstinspires.ftc.teamcode.opmode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.common.Bot;

@Autonomous(name = "TwoTip Blue", group = "Auto")
public class BlueTwoTip extends TwoTipBase {
    @Override
    protected Bot.Alliance getAlliance() {
        return Bot.Alliance.BLUE;
    }
}

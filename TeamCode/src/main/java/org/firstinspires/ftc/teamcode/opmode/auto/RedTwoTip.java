package org.firstinspires.ftc.teamcode.opmode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.common.Bot;

@Autonomous(name = "TwoTip Red", group = "Auto")
public class RedTwoTip extends TwoTipBase {
    @Override
    protected Bot.Alliance getAlliance() {
        return Bot.Alliance.RED;
    }
}

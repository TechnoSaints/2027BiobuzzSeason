package org.firstinspires.ftc.teamcode.opmode.auto;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.common.Bot;
import org.firstinspires.ftc.teamcode.common.PoseStorage;
import org.firstinspires.ftc.teamcode.common.constants.FieldConstants;

/** Shared robot setup for autonomous modes. */
public abstract class AllianceAutoOpMode extends LinearOpMode {
    protected Bot bot;
    protected Bot.Alliance alliance;

    protected abstract Bot.Alliance getAlliance();

    protected final boolean initializeAuto() {
        if (isStopRequested()) {
            return false;
        }
        alliance = getAlliance();
        Pose startPose = alliance == Bot.Alliance.BLUE
                ? FieldConstants.blueUpStartPose
                : FieldConstants.redUpStartPose;
        bot = new Bot(this, telemetry, alliance, startPose);
        bot.setAimTrimX(PoseStorage.loadAimTrimX(hardwareMap.appContext));
        bot.setFlywheelTrimRpm(PoseStorage.loadFlywheelTrimRpm(hardwareMap.appContext));
        bot.enableAutoAim();
        waitForStart();
        if (isStopRequested()) {
            stopBot();
            return false;
        }
        bot.storeFlower();
        bot.runIntakeForward(1.0);
        return true;
    }

    protected final void stopBot() {
        if (bot == null) {
            return;
        }
        bot.stopDrive();
        bot.stopKicker();
        bot.stopLauncher();
        bot.disableAutoAim();
        bot.stopAprilTagCamera();
        PoseStorage.save(
                hardwareMap.appContext,
                bot.getPose(),
                bot.getAimTrimX(),
                bot.getFlywheelTrimRpm());
    }

}

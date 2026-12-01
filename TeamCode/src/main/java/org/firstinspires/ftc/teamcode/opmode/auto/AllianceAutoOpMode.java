package org.firstinspires.ftc.teamcode.opmode.auto;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.common.Bot;
import org.firstinspires.ftc.teamcode.common.PoseStorage;
import org.firstinspires.ftc.teamcode.common.constants.FieldConstants;

/** Shared robot setup and odometry-based motion helpers for autonomous modes. */
public abstract class AllianceAutoOpMode extends LinearOpMode {
    protected static final double POSITION_TOLERANCE_INCHES = 0.5;

    private static final double FIELD_SIZE_INCHES = 144.0;
    private static final double FIELD_CENTER_INCHES = FIELD_SIZE_INCHES / 2.0;
    private static final double DRIVE_POWER = 0.3;
    private static final double HEADING_GAIN = 0.8;
    private static final double MAX_TURN_POWER = 0.25;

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

    protected final boolean driveToPose(
            Pose start,
            Pose target,
            double startHeading,
            double targetHeading) {
        Pose current = bot.getPose();
        double deltaX = target.x() - current.x();
        double deltaY = target.y() - current.y();
        double distanceRemaining = Math.hypot(deltaX, deltaY);

        if (distanceRemaining <= POSITION_TOLERANCE_INCHES) {
            bot.setDrivePowers(0.0, 0.0, 0.0);
            return true;
        }

        double totalDistance = start.distance(target);
        double progress = totalDistance <= POSITION_TOLERANCE_INCHES
                ? 1.0
                : Range.clip(1.0 - distanceRemaining / totalDistance, 0.0, 1.0);
        double desiredHeading = normalizeAngle(
                startHeading + normalizeAngle(targetHeading - startHeading) * progress);

        double speed = Math.min(DRIVE_POWER, Math.max(0.12, distanceRemaining * 0.12));
        double worldX = deltaX / distanceRemaining * speed;
        double worldY = deltaY / distanceRemaining * speed;
        double heading = current.heading();
        double forward = worldX * Math.cos(heading) + worldY * Math.sin(heading);
        double strafe = -worldX * Math.sin(heading) + worldY * Math.cos(heading);
        double headingError = normalizeAngle(desiredHeading - heading);
        double turn = Range.clip(
                headingError * HEADING_GAIN,
                -MAX_TURN_POWER,
                MAX_TURN_POWER);

        bot.setDrivePowers(forward, strafe, turn);
        return false;
    }

    protected final Pose targetForward(Pose start, double distance) {
        return new Pose(
                start.x() + distance * Math.cos(start.heading()),
                start.y() + distance * Math.sin(start.heading()),
                start.heading());
    }

    protected final Pose targetTowardNearestSideWall(Pose start, double distance) {
        double targetX = start.x() < FIELD_CENTER_INCHES
                ? Math.max(0.0, start.x() - distance)
                : Math.min(FIELD_SIZE_INCHES, start.x() + distance);
        return new Pose(targetX, start.y(), start.heading());
    }

    protected final Pose targetTowardCenter(Pose start, double maxDistance) {
        double deltaX = FIELD_CENTER_INCHES - start.x();
        double deltaY = FIELD_CENTER_INCHES - start.y();
        double distanceToCenter = Math.hypot(deltaX, deltaY);
        if (distanceToCenter <= POSITION_TOLERANCE_INCHES) {
            return start;
        }

        double distanceToTravel = Math.min(maxDistance, distanceToCenter);
        double scale = distanceToTravel / distanceToCenter;
        return new Pose(
                start.x() + deltaX * scale,
                start.y() + deltaY * scale,
                start.heading());
    }

    protected final double normalizeAngle(double angle) {
        return Math.atan2(Math.sin(angle), Math.cos(angle));
    }
}

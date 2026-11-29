package org.firstinspires.ftc.teamcode.common;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.common.components.Component;
import org.firstinspires.ftc.teamcode.common.components.IntakeFeeder;
import org.firstinspires.ftc.teamcode.common.components.Turret;
import org.firstinspires.ftc.teamcode.common.constants.FieldConstants;
import org.firstinspires.ftc.teamcode.common.constants.RobotConstants;
import org.firstinspires.ftc.teamcode.pedro.Constants;

/** Robot systems shared by the red and blue alliance configurations. */
public class Bot extends Component {
    public enum Alliance {
        RED,
        BLUE
    }

    private final Alliance alliance;
    private final IntakeFeeder intakeFeeder;
    /*
    private final FlowerBar flowerBar;
    */
    private final Turret turret;
    private final Follower follower;
    private boolean autoAimEnabled;

    public Bot(OpMode opMode, Telemetry telemetry, Alliance alliance, Pose initialPose) {
        super(telemetry);
        if (opMode == null) {
            throw new IllegalArgumentException("OpMode must be provided.");
        }
        if (alliance == null) {
            throw new IllegalArgumentException("Alliance must be RED or BLUE.");
        }
        if (initialPose == null) {
            throw new IllegalArgumentException("Initial pose must be provided.");
        }

        this.alliance = alliance;
        intakeFeeder = new IntakeFeeder(opMode.hardwareMap, telemetry);
        /*
        flowerBar = new FlowerBar(opMode.hardwareMap, telemetry);
        */
        turret = new Turret(opMode.hardwareMap, telemetry);
        /*
        intakeSensor = opMode.hardwareMap.get(DistanceSensor.class, "intakeSensor");
        kickerSensor = opMode.hardwareMap.get(DistanceSensor.class, "kickerSensor");
        */
        follower = Constants.create(opMode.hardwareMap);
        follower.setPose(initialPose);
    }

    public Alliance getAlliance() {
        return alliance;
    }

    public void runIntakeFeederForward(double powerProportion) {
        intakeFeeder.runForward(powerProportion);
    }

    public void runIntakeFeederReverse(double powerProportion) {
        intakeFeeder.runReverse(powerProportion);
    }

    public void stopIntakeFeeder() {
        intakeFeeder.stop();
    }

    public void setLauncherPower(double power) {
        turret.setLauncherPower(power);
    }

    public void setLauncherRpm(double rpm) {
        turret.setLauncherRpm(rpm);
    }

    public double getLauncherRpm() {
        return turret.getLauncherRpm();
    }

    public double getMaxLauncherRpm() {
        return turret.getMaxLauncherRpm();
    }

    public void stopLauncher() {
        turret.stopLauncher();
    }

    public void runKickerForward() {
        turret.runKickerForward();
    }

    public void runKickerReverse() {
        turret.runKickerReverse();
    }

    public void stopKicker() {
        turret.stopKicker();
    }

    public void setTurretAimPosition(double position) {
        turret.setAimPosition(position);
    }

    public double getTurretAimPosition() {
        return turret.getAimPosition();
    }

    public void enableAutoAim() {
        autoAimEnabled = true;
    }

    public void disableAutoAim() {
        autoAimEnabled = false;
    }

    public boolean isAutoAimEnabled() {
        return autoAimEnabled;
    }

    /*
    public double getIntakeSensorDistance(DistanceUnit unit) {
        return intakeSensor.getDistance(unit);
    }

    public double getKickerSensorDistance(DistanceUnit unit) {
        return kickerSensor.getDistance(unit);
    }
    */

    public void startTeleopDrive() {
        follower.manual(0.0, 0.0, 0.0);
    }

    public void setDrivePowers(double forward, double strafe, double turn) {
        follower.manual(forward, strafe, turn);
    }

    public void followPath(Path path, boolean holdEnd) {
        follower.holdEnd.set(holdEnd);
        follower.follow(path);
    }

    public Pose getPose() {
        return follower.pose();
    }

    public void stopDrive() {
        follower.stop();
        follower.update();
    }

    @Override
    public boolean isBusy() {
        return follower.isBusy();
    }

    @Override
    public void update() {
        follower.update();
        if (autoAimEnabled) {
            updateTurretAutoAim();
        }
    }

    private void updateTurretAutoAim() {
        Pose robotPose = follower.pose();
        Pose audienceCell = alliance == Alliance.BLUE
                ? FieldConstants.blueAudienceCellPose
                : FieldConstants.redAudienceCellPose;
        Pose oppositeAudienceCell = alliance == Alliance.BLUE
                ? FieldConstants.blueOppositeAudienceCellPose
                : FieldConstants.redOppositeAudienceCellPose;
        Pose targetCell = robotPose.distance(audienceCell) <= robotPose.distance(oppositeAudienceCell)
                ? audienceCell
                : oppositeAudienceCell;

        double targetBearing = Math.atan2(
                targetCell.y() - robotPose.y(),
                targetCell.x() - robotPose.x());
        double relativeBearing = Math.atan2(
                Math.sin(targetBearing - robotPose.heading()),
                Math.cos(targetBearing - robotPose.heading()));
        double servoPosition = RobotConstants.TurretConstants.AIM_FORWARD_POSITION
                + Math.toDegrees(relativeBearing)
                / RobotConstants.TurretConstants.AIM_SERVO_RANGE_DEGREES;
        turret.setAimPosition(servoPosition);

        double targetDistance = robotPose.distance(targetCell);
        double distanceFraction = Range.clip(
                (targetDistance - RobotConstants.TurretConstants.LAUNCHER_NEAR_DISTANCE_INCHES)
                        / (RobotConstants.TurretConstants.LAUNCHER_FAR_DISTANCE_INCHES
                        - RobotConstants.TurretConstants.LAUNCHER_NEAR_DISTANCE_INCHES),
                0.0,
                1.0);
        double targetLauncherRpm = RobotConstants.TurretConstants.LAUNCHER_NEAR_RPM
                + distanceFraction
                * (RobotConstants.TurretConstants.LAUNCHER_FAR_RPM
                - RobotConstants.TurretConstants.LAUNCHER_NEAR_RPM);
        turret.setLauncherRpm(targetLauncherRpm);
    }


}

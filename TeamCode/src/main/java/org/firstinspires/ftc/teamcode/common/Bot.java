package org.firstinspires.ftc.teamcode.common;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.common.components.AprilTagCamera;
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
    private final OpMode opMode;
    private boolean autoAimEnabled;
    private boolean kickerForwardRequested;
    private boolean hasLauncherTargetRpm;
    private double aimTrimX;
    private double flywheelTrimRpm;
    private double targetLauncherRpm;
    private AprilTagCamera aprilTagCamera;
    private long robotStationarySinceNanos;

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
        this.opMode = opMode;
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
        if (Double.isNaN(power) || Double.isInfinite(power)) {
            throw new IllegalArgumentException("Launcher power must be finite.");
        }
        hasLauncherTargetRpm = false;
        turret.setLauncherPower(power);
    }

    public void setLauncherRpm(double rpm) {
        if (Double.isNaN(rpm) || Double.isInfinite(rpm)) {
            throw new IllegalArgumentException("Launcher speed must be finite.");
        }
        targetLauncherRpm = Range.clip(
                rpm, -turret.getMaxLauncherRpm(), turret.getMaxLauncherRpm());
        hasLauncherTargetRpm = true;
        turret.setLauncherRpm(targetLauncherRpm);
    }

    public double getLauncherRpm() {
        return turret.getLauncherRpm();
    }

    public double getMaxLauncherRpm() {
        return turret.getMaxLauncherRpm();
    }

    public void stopLauncher() {
        targetLauncherRpm = 0.0;
        hasLauncherTargetRpm = true;
        turret.stopLauncher();
    }

    public boolean runKickerForward() {
        kickerForwardRequested = true;
        updateKickerGate();
        return isLauncherAtTargetVelocity();
    }

    public void runKickerReverse() {
        kickerForwardRequested = false;
        turret.runKickerReverse();
    }

    public void stopKicker() {
        kickerForwardRequested = false;
        turret.stopKicker();
    }

    public boolean isLauncherAtTargetVelocity() {
        if (!hasLauncherTargetRpm || targetLauncherRpm <= 0.0) {
            return false;
        }
        return Math.abs(turret.getLauncherRpm() - targetLauncherRpm)
                <= targetLauncherRpm
                * RobotConstants.TurretConstants.FLYWHEEL_VELOCITY_TOLERANCE_PERCENT;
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

    public void setAimTrimX(double trimInches) {
        if (Double.isNaN(trimInches) || Double.isInfinite(trimInches)) {
            throw new IllegalArgumentException("Aim trim must be finite.");
        }
        aimTrimX = trimInches;
    }

    public double getAimTrimX() {
        return aimTrimX;
    }

    public void adjustAimTrimX(double deltaInches) {
        if (Double.isNaN(deltaInches) || Double.isInfinite(deltaInches)) {
            throw new IllegalArgumentException("Aim trim adjustment must be finite.");
        }
        aimTrimX += deltaInches;
    }

    public void setFlywheelTrimRpm(double trimRpm) {
        if (Double.isNaN(trimRpm) || Double.isInfinite(trimRpm)) {
            throw new IllegalArgumentException("Flywheel trim must be finite.");
        }
        flywheelTrimRpm = Range.clip(
                trimRpm, -turret.getMaxLauncherRpm(), turret.getMaxLauncherRpm());
    }

    public double getFlywheelTrimRpm() {
        return flywheelTrimRpm;
    }

    public void adjustFlywheelTrimRpm(double deltaRpm) {
        if (Double.isNaN(deltaRpm) || Double.isInfinite(deltaRpm)) {
            throw new IllegalArgumentException("Flywheel trim adjustment must be finite.");
        }
        setFlywheelTrimRpm(flywheelTrimRpm + deltaRpm);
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

    /**
     * Relocalizes Pedro from a visible cell AprilTag using Limelight MegaTag2.
     * Returns true only when the robot and turret have been stationary for the
     * required interval and a useful camera pose was received.
     */
    public boolean relocalizeWithLimelight() {
        updateStationaryState();
        long now = System.nanoTime();
        long stationaryDuration =
                RobotConstants.LimelightConstants.RELOCALIZE_STATIONARY_DURATION_NANOS;
        if (now - robotStationarySinceNanos < stationaryDuration
                || !turret.isAimStationaryFor(stationaryDuration)) {
            return false;
        }

        if (aprilTagCamera == null) {
            aprilTagCamera = new AprilTagCamera(opMode.hardwareMap);
        }
        Pose limelightPose = aprilTagCamera.update(follower.pose());
        if (limelightPose == null) {
            return false;
        }

        follower.setPose(limelightPose);
        robotStationarySinceNanos = 0L;
        return true;
    }

    /**
     * Determines whether the nearer cell matching this robot's alliance is up.
     * A visible cell tag indicates up; no visible matching tag defaults to down.
     */
    public boolean isClosestColorMatchedCellUp() {
        if (aprilTagCamera == null) {
            aprilTagCamera = new AprilTagCamera(opMode.hardwareMap);
        }
        aprilTagCamera.update(follower.pose());

        Pose robotPose = follower.pose();
        Pose audienceCell = alliance == Alliance.BLUE
                ? FieldConstants.blueAudienceCellPose
                : FieldConstants.redUpStartCellPose;
        Pose oppositeAudienceCell = alliance == Alliance.BLUE
                ? FieldConstants.blueOppositeAudienceCellPose
                : FieldConstants.redOppositeUpStartCellPose;
        boolean audienceCellIsClosest =
                robotPose.distance(audienceCell) <= robotPose.distance(oppositeAudienceCell);
        int firstTagId;
        if (alliance == Alliance.BLUE) {
            firstTagId = audienceCellIsClosest
                    ? RobotConstants.LimelightConstants.BLUE_AUDIENCE_CELL_FIRST_TAG_ID
                    : RobotConstants.LimelightConstants.BLUE_OPPOSITE_CELL_FIRST_TAG_ID;
        } else {
            firstTagId = audienceCellIsClosest
                    ? RobotConstants.LimelightConstants.RED_AUDIENCE_CELL_FIRST_TAG_ID
                    : RobotConstants.LimelightConstants.RED_OPPOSITE_CELL_FIRST_TAG_ID;
        }

        java.util.List<Integer> visibleTagIds = aprilTagCamera.getVisibleCellTagIds();
        for (int tagId = firstTagId;
             tagId < firstTagId + RobotConstants.LimelightConstants.TAGS_PER_CELL;
             tagId++) {
            if (visibleTagIds.contains(tagId)) {
                return true;
            }
        }
        return false;
    }

    public void stopAprilTagCamera() {
        if (aprilTagCamera != null) {
            aprilTagCamera.stop();
            aprilTagCamera = null;
        }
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
        updateStationaryState();
        if (autoAimEnabled) {
            updateTurretAutoAim();
        }
        updateKickerGate();
    }

    private void updateKickerGate() {
        if (!kickerForwardRequested) {
            return;
        }
        if (isLauncherAtTargetVelocity()) {
            turret.runKickerForward();
        } else {
            turret.stopKicker();
        }
    }

    private void updateTurretAutoAim() {
        Pose robotPose = follower.pose();
        Pose audienceCell = applyAimTrim(alliance == Alliance.BLUE
                ? FieldConstants.blueAudienceCellPose
                : FieldConstants.redUpStartCellPose);
        Pose oppositeAudienceCell = applyAimTrim(alliance == Alliance.BLUE
                ? FieldConstants.blueOppositeAudienceCellPose
                : FieldConstants.redOppositeUpStartCellPose);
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
        setLauncherRpm(Range.clip(
                targetLauncherRpm + flywheelTrimRpm,
                0.0,
                turret.getMaxLauncherRpm()));
    }

    private boolean isRobotStationary() {
        Velocity velocity = follower.velocity();
        double linearSpeed = Math.hypot(velocity.vx, velocity.vy);
        double maxLinearSpeed =
                RobotConstants.LimelightConstants.RELOCALIZE_MAX_LINEAR_SPEED_INCHES_PER_SECOND;
        double maxAngularSpeed = Math.toRadians(
                RobotConstants.LimelightConstants
                        .RELOCALIZE_MAX_ANGULAR_SPEED_DEGREES_PER_SECOND);
        return linearSpeed <= maxLinearSpeed
                && Math.abs(velocity.omega) <= maxAngularSpeed;
    }

    private void updateStationaryState() {
        if (isRobotStationary()) {
            if (robotStationarySinceNanos == 0L) {
                robotStationarySinceNanos = System.nanoTime();
            }
        } else {
            robotStationarySinceNanos = 0L;
        }
    }

    private Pose applyAimTrim(Pose target) {
        return new Pose(target.x() + aimTrimX, target.y(), target.heading());
    }


}

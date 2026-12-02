package org.firstinspires.ftc.teamcode.common;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.common.components.AprilTagCamera;
import org.firstinspires.ftc.teamcode.common.components.Component;
import org.firstinspires.ftc.teamcode.common.components.FlowerManager;
import org.firstinspires.ftc.teamcode.common.components.Intake;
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
    private final Intake intake;
    private final FlowerManager flowerManager;
    /*
    private final FlowerBar flowerBar;
    */
    private final Turret turret;
    private final Follower follower;
    private final DcMotor leftFrontDrive;
    private final DcMotor rightFrontDrive;
    private final DcMotor leftRearDrive;
    private final DcMotor rightRearDrive;
    private final OpMode opMode;
    private boolean hasLauncherTargetRpm;
    private double aimTrimX;
    private double flywheelTrimRpm;
    private Double launcherRpmOverride;
    private double targetLauncherRpm;
    private boolean firing;
    private long firePhaseStartedNanos;
    private int fireCompletedCycles;
    private boolean fireKickerRunning;
    private AprilTagCamera aprilTagCamera;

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
        intake = new Intake(opMode.hardwareMap, telemetry);
        flowerManager = new FlowerManager(opMode.hardwareMap, telemetry);
        flowerManager.start();
        turret = new Turret(opMode.hardwareMap, telemetry);
        follower = Constants.create(opMode.hardwareMap);
        follower.setPose(initialPose);
        leftFrontDrive = opMode.hardwareMap.get(
                DcMotor.class, RobotConstants.Drivetrain.LEFT_FRONT_NAME);
        rightFrontDrive = opMode.hardwareMap.get(
                DcMotor.class, RobotConstants.Drivetrain.RIGHT_FRONT_NAME);
        leftRearDrive = opMode.hardwareMap.get(
                DcMotor.class, RobotConstants.Drivetrain.LEFT_REAR_NAME);
        rightRearDrive = opMode.hardwareMap.get(
                DcMotor.class, RobotConstants.Drivetrain.RIGHT_REAR_NAME);
        leftFrontDrive.setDirection(RobotConstants.Drivetrain.leftFrontMotorDirection);
        rightFrontDrive.setDirection(RobotConstants.Drivetrain.rightFrontMotorDirection);
        leftRearDrive.setDirection(RobotConstants.Drivetrain.leftRearMotorDirection);
        rightRearDrive.setDirection(RobotConstants.Drivetrain.rightRearMotorDirection);
        leftFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rightFrontDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        leftRearDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rightRearDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        leftFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftRearDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightRearDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        try {
            aprilTagCamera = new AprilTagCamera(opMode.hardwareMap);
        } catch (RuntimeException e) {
            aprilTagCamera = null;
            telemetry.addData("Limelight", "unavailable: " + e.getMessage());
        }
    }

    public java.util.List<Integer> getVisibleCellTagIds() {
        return aprilTagCamera == null
                ? java.util.Collections.<Integer>emptyList()
                : aprilTagCamera.getVisibleCellTagIds();
    }

    public Alliance getAlliance() {
        return alliance;
    }

    public void runIntakeForward(double powerProportion) {
        intake.runForward(powerProportion);
    }

    public void runIntakeReverse(double powerProportion) {
        intake.runReverse(powerProportion);
    }

    public void stopIntake() {
        intake.stop();
    }

    public void setFlowerPosition(double position) {
        flowerManager.setPosition(position);
    }

    public void startFlower() {
        flowerManager.start();
    }

    public void storeFlower() {
        flowerManager.store();
    }

    public void downFlower() {
        flowerManager.down();
    }

    public double getFlowerPosition() {
        return flowerManager.getPosition();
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
        launcherRpmOverride = null;
        targetLauncherRpm = 0.0;
        hasLauncherTargetRpm = true;
        turret.stopLauncher();
    }

    /**
     * Starts a shot when no shot is already in progress by pulsing the kicker.
     */
    public boolean fire() {
        if (firing) {
            return false;
        }
        turret.runKickerForward();
        firePhaseStartedNanos = System.nanoTime();
        fireCompletedCycles = 0;
        fireKickerRunning = true;
        firing = true;
        return true;
    }

    public boolean isFiring() {
        return firing;
    }

    public void runKickerForward() {
        firing = false;
        fireKickerRunning = true;
        turret.runKickerForward();
    }

    public void runKickerReverse() {
        firing = false;
        fireKickerRunning = false;
        turret.runKickerReverse();
    }

    public void stopKicker() {
        firing = false;
        fireKickerRunning = false;
        turret.stopKicker();
    }

    public boolean isLauncherAtTargetVelocity() {
        return hasLauncherTargetRpm && turret.isLauncherAtTargetVelocity();
    }

    public void setTurretAimPosition(double position) {
        turret.setAimPosition(position);
    }

    public void setTurretAimDegrees(double degrees) {
        if (!Double.isFinite(degrees)) {
            throw new IllegalArgumentException("Turret angle must be finite.");
        }
        // 0 degrees is explicitly anchored at AIM_FORWARD_POSITION (0.22).
        double zeroDegreesServoPosition = RobotConstants.TurretConstants.AIM_FORWARD_POSITION;
        double servoPosition = zeroDegreesServoPosition
                + degrees / RobotConstants.TurretConstants.AIM_SERVO_RANGE_DEGREES;
        turret.setAimPosition(servoPosition);
    }

    public double getTurretAimPosition() {
        return turret.getAimPosition();
    }

    public void setLauncherRpmOverride(double rpm) {
        if (!Double.isFinite(rpm)) {
            throw new IllegalArgumentException("Launcher override speed must be finite.");
        }
        launcherRpmOverride = Range.clip(rpm, 0.0, turret.getMaxLauncherRpm());
    }

    public void clearLauncherRpmOverride() {
        launcherRpmOverride = null;
    }

    public void enableAutoAim() {
        // Auto aim is intentionally disabled.
    }

    public void disableAutoAim() {
        // Auto aim is intentionally disabled.
    }

    public boolean isAutoAimEnabled() {
        return false;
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

    public void setDrivePowersOpenLoop(double forward, double strafe, double turn) {
        double leftFrontPower = forward + strafe + turn;
        double rightFrontPower = forward - strafe - turn;
        double leftRearPower = forward - strafe + turn;
        double rightRearPower = forward + strafe - turn;

        double maxMagnitude = Math.max(
                Math.max(Math.abs(leftFrontPower), Math.abs(rightFrontPower)),
                Math.max(Math.abs(leftRearPower), Math.abs(rightRearPower)));
        if (maxMagnitude > 1.0) {
            leftFrontPower /= maxMagnitude;
            rightFrontPower /= maxMagnitude;
            leftRearPower /= maxMagnitude;
            rightRearPower /= maxMagnitude;
        }

        leftFrontDrive.setPower(leftFrontPower);
        rightFrontDrive.setPower(rightFrontPower);
        leftRearDrive.setPower(leftRearPower);
        rightRearDrive.setPower(rightRearPower);
    }

    public void followPath(Path path, boolean holdEnd) {
        follower.holdEnd.set(holdEnd);
        follower.follow(path);
    }

    public void setPose(Pose pose) {
        follower.setPose(pose);
    }

    public Pose getPose() {
        return follower.pose();
    }

    /**
     * Determines whether the nearer cell matching this robot's alliance is up.
     * A visible cell tag indicates up; no visible matching tag defaults to down.
     */
    public boolean isClosestColorMatchedCellUp() {
        if (aprilTagCamera == null) {
            return false;
        }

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
        setDrivePowersOpenLoop(0.0, 0.0, 0.0);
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
        if (aprilTagCamera != null) {
            aprilTagCamera.update();
        }
        updateFiringState();
        updateLauncherRpmForTargetDistance();
        if (isAutoAimEnabled()) {
            updateTurretAutoAim();
        }
        turret.update();
    }

    public void updateWithoutOdometry() {
        if (aprilTagCamera != null) {
            aprilTagCamera.update();
        }
        updateFiringState();
        updateLauncherRpmForTargetDistance();
        if (isAutoAimEnabled()) {
            updateTurretAutoAim();
        }
        turret.update();
    }

    private void updateFiringState() {
        if (!firing) {
            return;
        }

        long now = System.nanoTime();
        if (fireKickerRunning) {
            if (now - firePhaseStartedNanos
                    < RobotConstants.TurretConstants.KICKER_FIRE_ON_DURATION_NANOS) {
                return;
            }
            turret.stopKicker();
            fireKickerRunning = false;
            firePhaseStartedNanos = now;
            return;
        }

        if (now - firePhaseStartedNanos
                < RobotConstants.TurretConstants.KICKER_FIRE_OFF_DURATION_NANOS) {
            return;
        }

        fireCompletedCycles++;
        if (fireCompletedCycles >= RobotConstants.TurretConstants.KICKER_FIRE_CYCLES) {
            firing = false;
            return;
        }

        turret.runKickerForward();
        fireKickerRunning = true;
        firePhaseStartedNanos = now;
    }

    private void updateTurretAutoAim() {
        Pose robotPose = follower.pose();
        Pose targetCell = getClosestTargetCell(robotPose);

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
    }

    private void updateLauncherRpmForTargetDistance() {
        if (launcherRpmOverride != null) {
            setLauncherRpm(launcherRpmOverride);
            return;
        }

        Pose robotPose = follower.pose();
        Pose targetCell = getClosestTargetCell(robotPose);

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

    private Pose getClosestTargetCell(Pose robotPose) {
        Pose audienceCell = applyAimTrim(alliance == Alliance.BLUE
                ? FieldConstants.blueAudienceCellPose
                : FieldConstants.redUpStartCellPose);
        Pose oppositeAudienceCell = applyAimTrim(alliance == Alliance.BLUE
                ? FieldConstants.blueOppositeAudienceCellPose
                : FieldConstants.redOppositeUpStartCellPose);
        return robotPose.distance(audienceCell) <= robotPose.distance(oppositeAudienceCell)
                ? audienceCell
                : oppositeAudienceCell;
    }

    private Pose applyAimTrim(Pose target) {
        return new Pose(target.x() + aimTrimX, target.y(), target.heading());
    }


}

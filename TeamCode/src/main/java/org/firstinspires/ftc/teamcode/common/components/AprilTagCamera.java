package org.firstinspires.ftc.teamcode.common.components;

import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.teamcode.common.constants.RobotConstants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reads cell AprilTags with a Limelight 3A and converts MegaTag2's field pose
 * into Pedro Pathing's inch/radian Pose.
 *
 * <p>Configure the Limelight's AprilTag field map and camera mounting pose in
 * its web interface. The map must use the same origin and axis directions as
 * Pedro. Enter the lens height and pitch from LimelightConstants there.</p>
 */
public final class AprilTagCamera {
    private final Limelight3A limelight;
    private Pose latestPedroPose;
    private List<Integer> visibleCellTagIds = Collections.emptyList();

    public AprilTagCamera(HardwareMap hardwareMap) {
        if (hardwareMap == null) {
            throw new IllegalArgumentException("HardwareMap must be provided.");
        }

        limelight = hardwareMap.get(
                Limelight3A.class, RobotConstants.LimelightConstants.LIMELIGHT_NAME);
        if (!limelight.pipelineSwitch(RobotConstants.LimelightConstants.LIMELIGHT_PIPELINE)) {
            throw new IllegalStateException("Could not select the Limelight AprilTag pipeline.");
        }
        limelight.start();
    }

    /**
     * Updates MegaTag2 with the current Pedro heading and returns the camera's
     * robot field pose, or null until a valid cell AprilTag result is available.
     */
    public Pose update(Pose currentPedroPose) {
        if (currentPedroPose == null) {
            throw new IllegalArgumentException("Current Pedro pose must be provided.");
        }

        latestPedroPose = null;
        visibleCellTagIds = Collections.emptyList();
        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) {
            return null;
        }

        List<Integer> cellTagIds = findVisibleCellTags(result);
        visibleCellTagIds = Collections.unmodifiableList(cellTagIds);
        if (cellTagIds.isEmpty()
                || !limelight.updateRobotOrientation(
                Math.toDegrees(currentPedroPose.heading()))
                || result.getBotposeTagCount() <= 0) {
            return null;
        }

        Pose3D limelightPose = result.getBotpose_MT2();
        Position positionInInches = limelightPose.getPosition().toUnit(DistanceUnit.INCH);
        double x = positionInInches.x;
        double y = positionInInches.y;
        double heading = limelightPose.getOrientation().getYaw(AngleUnit.RADIANS);
        if (!isFinite(x) || !isFinite(y) || !isFinite(heading)) {
            return null;
        }

        latestPedroPose = new Pose(x, y, heading);
        return latestPedroPose;
    }

    public Pose getLatestPedroPose() {
        return latestPedroPose;
    }

    public List<Integer> getVisibleCellTagIds() {
        return visibleCellTagIds;
    }

    public void stop() {
        limelight.stop();
    }

    private List<Integer> findVisibleCellTags(LLResult result) {
        List<Integer> ids = new ArrayList<>();
        for (LLResultTypes.FiducialResult fiducial : result.getFiducialResults()) {
            int id = fiducial.getFiducialId();
            if (id >= RobotConstants.LimelightConstants.FIRST_CELL_TAG_ID
                    && id <= RobotConstants.LimelightConstants.LAST_CELL_TAG_ID) {
                ids.add(id);
            }
        }
        return ids;
    }

    private boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }
}

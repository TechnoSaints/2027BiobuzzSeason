package org.firstinspires.ftc.teamcode.common.components;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.common.constants.RobotConstants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reads which cell AprilTags a Limelight 3A currently sees. The Limelight must be
 * configured with an AprilTag pipeline at LimelightConstants.LIMELIGHT_PIPELINE.
 */
public final class AprilTagCamera {
    private final Limelight3A limelight;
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

    /** Refreshes the list of visible cell AprilTag IDs from the latest Limelight result. */
    public void update() {
        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) {
            visibleCellTagIds = Collections.emptyList();
            return;
        }
        visibleCellTagIds = Collections.unmodifiableList(findVisibleCellTags(result));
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
}

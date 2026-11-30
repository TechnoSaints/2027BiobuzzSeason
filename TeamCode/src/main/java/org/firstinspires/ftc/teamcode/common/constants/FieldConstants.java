package org.firstinspires.ftc.teamcode.common.constants;

import com.pedropathing.math.Pose;

public class FieldConstants {
    private static final double FIELD_WIDTH_INCHES = 144.0;

    public static Pose autoStartPose = new Pose(11.5, 16, Math.toRadians(270));
    public static Pose teleopStartPose = new Pose(7.5, 8, Math.toRadians(90));
    // Estimated poses in inches, using the lower-left field corner as (0, 0).
    public static final Pose redCornerIntakePose =
            new Pose(11.5, 11.0, Math.toRadians(270));
    public static final Pose blueCornerIntakePose =
            mirrorForBlueAlliance(redCornerIntakePose);
    public static final Pose redParkPose =
            new Pose(18.0, 12.0, Math.toRadians(90));
    public static final Pose blueParkPose =
            mirrorForBlueAlliance(redParkPose);
    public static final Pose redSideWallFlowerPickupPose =
            new Pose(22.0, 38.0, Math.toRadians(180));
    public static final Pose blueSideWallFlowerPickupPose =
            mirrorForBlueAlliance(redSideWallFlowerPickupPose);
    public static final Pose redBackWallFlowerPickupPose =
            new Pose(48.0, 122.0, Math.toRadians(90));
    public static final Pose blueBackWallFlowerPickupPose =
            mirrorForBlueAlliance(redBackWallFlowerPickupPose);

//    public static Pose cornerIntakePose = new Pose(11.5,11,Math.toRadians(270));
//    public static Pose sideFlowerSetupPose = new Pose(30, 37 , Math.toRadians(180));
//    public static Pose sideFlowerPickupPose = new Pose(22,38,Math.toRadians(180));
//    public static Pose farFlowerSetupPose = new Pose(47, 108, Math.toRadians(90));
//    public static Pose farFlowerPickupPose = new Pose(48, 122, Math.toRadians(90));
//    public static Pose teamSetupPose = new Pose(34, 83, Math.toRadians(180));
//    public static Pose teamPickupPose = new Pose(25, 83, Math.toRadians(180));
//    public static Pose teamShootPose = new Pose(35, 118, Math.toRadians(180));
//    public static Pose parkStrafePose = new Pose(35, 63, Math.toRadians(270));
//    public static Pose parkSetupPose = new Pose(9, 63, Math.toRadians(270));
//    public static Pose parkPose = new Pose(13, 93, Math.toRadians(270));
//
    // Cell centers use Pedro field coordinates in inches: origin at the lower-left,
    // +X to the right, and +Y toward the top of the field.
    public static Pose redAudienceCellPose = new Pose(60, 60);
    public static Pose redOppositeAudienceCellPose = new Pose(60, 84);
    public static Pose blueAudienceCellPose = mirrorForBlueAlliance(redAudienceCellPose);
    public static Pose blueOppositeAudienceCellPose =
            mirrorForBlueAlliance(redOppositeAudienceCellPose);
    public static final double CELL_CENTER_UP_HEIGHT_INCHES = 59.0;

//
//    // Control points for sideFlowerPickupPose to farFlowerSetupPose
//    public static Pose controlPoint1 = new Pose(17, 47);
//    public static Pose controlPoint2 = new Pose(34, 53);
//    public static Pose controlPoint3 = new Pose(-9, 37);
//    public static Pose controlPose4 = new Pose(178, 77);
//    public static Pose controlPoint5 = new Pose(-214, 94);
//    public static Pose controlPoint6 = new Pose(314,27);
//    public static Pose controlPoint7 = new Pose(-192, 154);
//    public static Pose controlPoint8 = new Pose(145, 59);
//    public static Pose controlPoint9 = new Pose(6, 118);
//    public static Pose controlPoint10 = new Pose(46, 111);

    private static Pose mirrorForBlueAlliance(Pose redPose) {
        double mirroredHeading = Math.atan2(
                Math.sin(Math.PI - redPose.heading()),
                Math.cos(Math.PI - redPose.heading()));
        return new Pose(
                FIELD_WIDTH_INCHES - redPose.x(),
                redPose.y(),
                mirroredHeading);
    }
}

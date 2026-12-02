package org.firstinspires.ftc.teamcode.common.constants;

import com.pedropathing.math.Pose;

public class FieldConstants {
    private static final double FIELD_WIDTH_INCHES = 141.5;
    private static final Pose CENTER = new Pose(70.75, 70.75, Math.toRadians(90));

    // Estimated poses in inches, using the lower-left field corner as (0, 0).
    public static final Pose bottomLeftStartPose = new Pose(60, 8, Math.toRadians(90));
    public static final Pose topLeftStartPose = new Pose(60, 133.5, Math.toRadians(270));
    public static final Pose topRightStartPose = mirrorForBlueAlliance(bottomLeftStartPose);
    public static final Pose bottomRightStartPose = mirrorForBlueAlliance(topLeftStartPose);
    public static final Pose redUpStartPose = new Pose(54, 14.75, Math.toRadians(270));
    // Same x as redUpStartPose, rotated 180 degrees and placed at the bottom edge start y.
    public static final Pose redDownStartPose = new Pose(
            redUpStartPose.x(),
            FIELD_WIDTH_INCHES - redUpStartPose.y(),
            Math.toRadians(90));
    public static final Pose redGardenIntakePose =
            new Pose(10, 30, Math.toRadians(270));

    public static final Pose redGardenIntakeFinalPose =
            new Pose(8, 17.5, Math.toRadians(270));
    public static final Pose redParkSetupPose =
            new Pose(18, 46.75, Math.toRadians(0));
    public static final Pose redParkPose =
            new Pose(15, 94.75, Math.toRadians(0));
    public static final Pose redSideWallFlowerSetupPose =
            new Pose(36.0, 46.75, Math.toRadians(180));
    public static final Pose redSideWallFlowerPickupPose =
            new Pose(22.0, 46.75, Math.toRadians(180));

    public static final Pose redBackWallFlowerSetupPose =
            new Pose(46.75, 95.5, Math.toRadians(90));

    public static final Pose redBackWallFlowerPickupPose =
            new Pose(46.75, 119.5, Math.toRadians(90));
    public static Pose redUpStartCellPose = new Pose(58.75, 62.75);
    public static final Pose redOppositeUpStartCellPose = new Pose(58.75, 78.75);
    public static final Pose blueUpStartPose = mirrorForBlueAlliance(redUpStartPose);
    public static final Pose blueDownStartPose = mirrorForBlueAlliance(redDownStartPose);
    public static final Pose blueGardenIntakePose =
            mirrorForBlueAlliance(redGardenIntakePose);
    public static final Pose blueGardenIntakeFinalPose =
            mirrorForBlueAlliance(redGardenIntakeFinalPose);
    public static final Pose blueParkSetupPose = mirrorForBlueAlliance(redParkSetupPose);
    public static final Pose blueParkPose = mirrorForBlueAlliance(redParkPose);
    public static final Pose blueSideWallFlowerSetupPose =
            mirrorForBlueAlliance(redSideWallFlowerSetupPose);
    public static final Pose blueSideWallFlowerPickupPose =
            mirrorForBlueAlliance(redSideWallFlowerPickupPose);
    public static final Pose blueBackWallFlowerSetupPose =
            mirrorForBlueAlliance(redBackWallFlowerSetupPose);
    public static final Pose blueBackWallFlowerPickupPose =
            mirrorForBlueAlliance(redBackWallFlowerPickupPose);
    public static final Pose blueAudienceCellPose = mirrorForBlueAlliance(redUpStartCellPose);
    public static final Pose blueOppositeAudienceCellPose =
            mirrorForBlueAlliance(redOppositeUpStartCellPose);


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

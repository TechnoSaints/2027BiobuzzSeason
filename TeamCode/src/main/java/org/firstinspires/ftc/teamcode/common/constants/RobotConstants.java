package org.firstinspires.ftc.teamcode.common.constants;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * RobotConstants holds all the hardware configuration and tuning values.
 * Centralizing these values makes it easy to update names and constants in one place.
 */
public class RobotConstants {

    // Drivetrain-specific constants
    public static class Drivetrain {
        // Motor names must match your Hardware Config on the Driver Station
        public static final String LEFT_FRONT_NAME = "leftFrontDrive";
        public static final String LEFT_REAR_NAME = "leftRearDrive";
        public static final String RIGHT_FRONT_NAME = "rightFrontDrive";
        public static final String RIGHT_REAR_NAME = "rightRearDrive";

        // Measurement constants for distance calculations
        public static double wheelDiameterMM = 110.0;
        public static double wheelDiameterInches = wheelDiameterMM / 25.4;
        public static double wheelCircumferenceInches = Math.PI * wheelDiameterInches;

        // Motor directions: If the robot moves backward, flip these!
        public static DcMotorSimple.Direction leftFrontMotorDirection = DcMotorSimple.Direction.REVERSE;
        public static DcMotorSimple.Direction leftRearMotorDirection = DcMotorSimple.Direction.REVERSE;
        public static DcMotorSimple.Direction rightFrontMotorDirection = DcMotorSimple.Direction.FORWARD;
        public static DcMotorSimple.Direction rightRearMotorDirection = DcMotorSimple.Direction.FORWARD;

        public static double maxAutoPower = 0.5;
        /** Maximum change in normalized drivetrain command per second. */
        public static double maxDriveAcceleration = 2.0;
        public static double aimP = .023;
        public static double aimI = 0.0;
        public static double aimD = 0.0005;
        public static double aimF = 0.09;
        public static double targetError = 0.5;
    }

    // Intake-specific constants
    public static class Intake {
        public static final String Flower_Servo_Name = "flowerServo";
        
        // Power levels for different intake actions
        public static double maxMovePower = 1.0;
        public static double stopPower = 0.0;
        public static double lockPower = 0.98;
        public static final double FLOWER_STORE_POSITION = 1.0;
        public static final double FLOWER_INTAKE_POSITION = 0.31;
    }

    /** One 435 RPM motor shared by the intake and feeder mechanisms. */
    public static class IntakeFeeder {
        public static final String MOTOR_NAME = "feeder";
        public static final DcMotorSimple.Direction MOTOR_DIRECTION =
                DcMotorSimple.Direction.REVERSE;
        public static final double MOTOR_RATED_RPM = 1150.0;
    }

    public static class Feeder {
        // Power levels for different intake actions
        public static double maxMovePower = 1.0;
        public static double stopPower = 0.0;
        public static double lockPower = 0.98;
        public static final String FEEDER_GATE_NAME = "gate";
        public static final double FEEDER_GATE_CLOSED_POSITION = 0.0;
        public static final double FEEDER_GATE_OPEN_POSITION = 1.0;
    }

    public static class LimelightConstants {
        public static final String LIMELIGHT_NAME = "limelight-pollen";
        public static final int LIMELIGHT_PIPELINE = 0;
        public static final int FIRST_CELL_TAG_ID = 30;
        public static final int LAST_CELL_TAG_ID = 45;
        public static final int RED_OPPOSITE_CELL_FIRST_TAG_ID = 30;
        public static final int RED_AUDIENCE_CELL_FIRST_TAG_ID = 34;
        public static final int BLUE_AUDIENCE_CELL_FIRST_TAG_ID = 38;
        public static final int BLUE_OPPOSITE_CELL_FIRST_TAG_ID = 42;
        public static final int TAGS_PER_CELL = 4;
        public static final double LENS_HEIGHT_ABOVE_FLOOR_MM = 423.2356049242;
        public static final double LENS_ANGLE_ABOVE_HORIZONTAL_DEGREES = 35.0;
        public static final long RELOCALIZE_STATIONARY_DURATION_NANOS = 250_000_000L;
        public static final double RELOCALIZE_MAX_LINEAR_SPEED_INCHES_PER_SECOND = 0.5;
        public static final double RELOCALIZE_MAX_ANGULAR_SPEED_DEGREES_PER_SECOND = 3.0;
        public static final double aimError = 1.0; //Degrees
        public static final double AIM_GAIN = 0.025;
        public static final double MAX_AIM_TURN = 0.35;
    }

    public static class TurretConstants {
        public static final String LAUNCHER_MOTOR_NAME = "turretLauncher";
        public static final String KICKER_MOTOR_NAME = "turretKicker";
        public static final String AIM_SERVO_NAME = "turretAim";
        public static final DcMotorSimple.Direction LAUNCHER_MOTOR_DIRECTION =
                DcMotorSimple.Direction.FORWARD;
        public static final DcMotorSimple.Direction KICKER_MOTOR_DIRECTION =
                DcMotorSimple.Direction.REVERSE;
        public static final double LAUNCHER_RATED_RPM = 6000.0;
        public static final double KICKER_RATED_RPM = 1150.0;
        public static final double KICKER_POWER_PROPORTION = 0.6;
        public static final double LAUNCHER_ENCODER_TICKS_PER_REV = 28.0;
        public static final double AIM_FORWARD_POSITION = 0.22;
        public static final double AIM_SERVO_RANGE_DEGREES = 355.0;
        public static final double AIM_SERVO_PWM_MIN_MICROSECONDS = 500.0;
        public static final double AIM_SERVO_PWM_MAX_MICROSECONDS = 2500.0;
        public static final double LAUNCHER_NEAR_DISTANCE_INCHES = 24.0;
        public static final double LAUNCHER_FAR_DISTANCE_INCHES = 72;
        public static final double LAUNCHER_NEAR_RPM = 3750.0;
        public static final double LAUNCHER_FAR_RPM = 4500.0;
        public static final double FLYWHEEL_VELOCITY_TOLERANCE_PERCENT = 0.05;
        public static final double LAUNCHER_VELOCITY_P = 235.80;
        public static final double LAUNCHER_VELOCITY_I = 0.0;
        public static final double LAUNCHER_VELOCITY_D = 0.0;
        public static final double LAUNCHER_VELOCITY_F = 12.348;
    }

}

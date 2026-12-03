package org.firstinspires.ftc.teamcode.common.components;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.common.constants.RobotConstants;

/** Controls the intake motors. */
public class Intake extends Component {
    private final DcMotorEx motor;
    private final DcMotorEx secondMotor;

    public Intake(HardwareMap hardwareMap, Telemetry telemetry) {
        super(telemetry);
        motor = hardwareMap.get(
                DcMotorEx.class, RobotConstants.Intake.MOTOR_NAME);
        motor.setDirection(RobotConstants.Intake.MOTOR_DIRECTION);
        secondMotor = hardwareMap.get(
                DcMotorEx.class, RobotConstants.Intake.SECOND_MOTOR_NAME);
        secondMotor.setDirection(RobotConstants.Intake.MOTOR_DIRECTION);
    }

    /** Runs the intake motor forward at a power proportion from 0.0 to 1.0. */
    public void runForward(double powerProportion) {
        double power = validatePowerProportion(powerProportion);
        motor.setPower(power);
        secondMotor.setPower(power);
    }

    /** Runs the intake motor in reverse at a power proportion from 0.0 to 1.0. */
    public void runReverse(double powerProportion) {
        double power = -validatePowerProportion(powerProportion);
        motor.setPower(power);
        secondMotor.setPower(power);
    }

    public void stop() {
        motor.setPower(0.0);
        secondMotor.setPower(0.0);
    }

    private double validatePowerProportion(double powerProportion) {
        if (!Double.isFinite(powerProportion)) {
            throw new IllegalArgumentException("Power proportion must be finite.");
        }
        return Range.clip(powerProportion, 0.0, 1.0);
    }

    @Override
    protected void update() {
        // The intake motors are controlled directly by their run and stop methods.
    }
}

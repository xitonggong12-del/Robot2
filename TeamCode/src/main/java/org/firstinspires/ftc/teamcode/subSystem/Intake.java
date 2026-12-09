package org.firstinspires.ftc.teamcode.subSystem;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * Intake: REV HD Hex Motor (REV-41-1291). Config name: "intake".
 */
public class Intake {

    public static double IN_POWER = 0.8;
    public static double OUT_POWER = 0.6;

    // If "in" spits game pieces out, change this to REVERSE.
    private static final DcMotorSimple.Direction DIRECTION = DcMotorSimple.Direction.FORWARD;

    private final DcMotor motor;

    public Intake(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotor.class, "intake");
        motor.setDirection(DIRECTION);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    /** Forward: pull game pieces in. */
    public void in() { motor.setPower(IN_POWER); }

    /** Reverse: push game pieces out. */
    public void out() { motor.setPower(-OUT_POWER); }

    public void stop() { motor.setPower(0); }

    public double getPower() { return motor.getPower(); }
}

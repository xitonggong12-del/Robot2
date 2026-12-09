package org.firstinspires.ftc.teamcode.subSystem;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * Flower arm: REV HD Core Hex Motor (REV-41-1300). Config name: "flower".
 * BRAKE so the arm holds its place when released.
 */
public class Flower {

    public static double FORWARD_POWER = 0.5;
    public static double REVERSE_POWER = 0.5;

    // If "forward" moves the arm the wrong way, change this to REVERSE.
    private static final DcMotorSimple.Direction DIRECTION = DcMotorSimple.Direction.FORWARD;

    private final DcMotor motor;

    public Flower(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotor.class, "flower");
        motor.setDirection(DIRECTION);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void forward() { motor.setPower(FORWARD_POWER); }

    public void reverse() { motor.setPower(-REVERSE_POWER); }

    public void stop() { motor.setPower(0); }

    public double getPower() { return motor.getPower(); }
}

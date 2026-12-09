package org.firstinspires.ftc.teamcode.AopModes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * Robot2 TeleOp.
 * Gamepad 1 (driver):
 *   Left stick: drive / strafe. Right stick X: turn.
 *   X: rotateServo clockwise to its end. Y: rotateServo counterclockwise to its end.
 * Gamepad 2 (operator):
 *   RB / LB: intake in / out. RT / LT: shooter forward / reverse.
 *   A: open / close openServo1. B: open / close openServo2.
 *   D-pad up / down: swing arm.
 */
@TeleOp(name = "Robot2 - TeleOp", group = "Robot2")
public class Robot2TeleOp extends LinearOpMode {

    // Total travel of your servo model in degrees (many are 180; goBILDA torque/speed servos are 300).
    private static final double SERVO_RANGE_DEG = 180;

    // Open/close servos: closed at 0 degrees, open at 120 degrees.
    private static final double CLOSED_POS = 0.0;
    private static final double OPEN_POS = 120 / SERVO_RANGE_DEG;

    // Rotate servo: two ends 180 degrees apart. If X turns it the wrong way, swap these two.
    private static final double ROTATE_CW_POS = 0.0;
    private static final double ROTATE_CCW_POS = 180 / SERVO_RANGE_DEG;

    private static final double ARM_POWER = 0.5;

    // Wheel directions. If a wheel spins backward when driving forward, flip only that line.
    private static final DcMotorSimple.Direction FL_DIR = DcMotorSimple.Direction.REVERSE;
    private static final DcMotorSimple.Direction FR_DIR = DcMotorSimple.Direction.FORWARD;
    private static final DcMotorSimple.Direction BL_DIR = DcMotorSimple.Direction.REVERSE;
    private static final DcMotorSimple.Direction BR_DIR = DcMotorSimple.Direction.FORWARD;

    private DcMotor fl, fr, bl, br, intake, shooter, arm;
    private Servo openServo1, openServo2, rotateServo;

    @Override
    public void runOpMode() {
        fl = initDriveMotor("fl", FL_DIR);
        fr = initDriveMotor("fr", FR_DIR);
        bl = initDriveMotor("bl", BL_DIR);
        br = initDriveMotor("br", BR_DIR);
        intake = hardwareMap.get(DcMotor.class, "intake");
        shooter = hardwareMap.get(DcMotor.class, "shooter");
        arm = hardwareMap.get(DcMotor.class, "arm");
        arm.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); // hold the arm when released
        openServo1 = hardwareMap.get(Servo.class, "openServo1");
        openServo2 = hardwareMap.get(Servo.class, "openServo2");
        rotateServo = hardwareMap.get(Servo.class, "rotateServo");

        telemetry.addLine("Robot2 ready");
        telemetry.update();
        waitForStart();

        // Servos only move once Start is pressed.
        boolean open1 = false, open2 = false;
        boolean lastA = false, lastB = false;
        openServo1.setPosition(CLOSED_POS);
        openServo2.setPosition(CLOSED_POS);
        rotateServo.setPosition(ROTATE_CW_POS);

        while (opModeIsActive()) {
            // Left stick: drive / strafe. Right stick X: turn.
            drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

            // Gamepad 2: intake, shooter, arm, open/close servos.
            intake.setPower(gamepad2.right_bumper ? 0.5 : gamepad2.left_bumper ? -0.5 : 0);
            shooter.setPower(gamepad2.right_trigger > 0.1 ? 1 : gamepad2.left_trigger > 0.1 ? -1 : 0);
            arm.setPower(gamepad2.dpad_up ? ARM_POWER : gamepad2.dpad_down ? -ARM_POWER : 0);

            // A / B toggle each open/close servo once per press.
            if (gamepad2.a && !lastA) open1 = !open1;
            if (gamepad2.b && !lastB) open2 = !open2;
            lastA = gamepad2.a;
            lastB = gamepad2.b;
            openServo1.setPosition(open1 ? OPEN_POS : CLOSED_POS);
            openServo2.setPosition(open2 ? OPEN_POS : CLOSED_POS);

            if (gamepad1.x) rotateServo.setPosition(ROTATE_CW_POS);
            if (gamepad1.y) rotateServo.setPosition(ROTATE_CCW_POS);

            telemetry.addData("FL / FR", "%.2f / %.2f", fl.getPower(), fr.getPower());
            telemetry.addData("BL / BR", "%.2f / %.2f", bl.getPower(), br.getPower());
            telemetry.addData("openServo1 / openServo2", "%s / %s", open1 ? "open" : "closed", open2 ? "open" : "closed");
            telemetry.addData("rotateServo", "%.2f", rotateServo.getPosition());
            telemetry.addData("arm power", "%.2f", arm.getPower());
            telemetry.update();
        }

        drive(0, 0, 0);
        intake.setPower(0);
        shooter.setPower(0);
        arm.setPower(0);
    }

    private DcMotor initDriveMotor(String name, DcMotorSimple.Direction direction) {
        DcMotor motor = hardwareMap.get(DcMotor.class, name);
        motor.setDirection(direction);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        return motor;
    }

    /** forward: + is forward, strafe: + is right, turn: + is clockwise. */
    private void drive(double forward, double strafe, double turn) {
        double flPower = forward + strafe + turn;
        double frPower = forward - strafe - turn;
        double blPower = forward - strafe + turn;
        double brPower = forward + strafe - turn;

        double max = Math.max(1.0, Math.max(
                Math.max(Math.abs(flPower), Math.abs(frPower)),
                Math.max(Math.abs(blPower), Math.abs(brPower))));

        fl.setPower(flPower / max);
        fr.setPower(frPower / max);
        bl.setPower(blPower / max);
        br.setPower(brPower / max);
    }
}

package org.firstinspires.ftc.teamcode.AopModes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

/** Single-motor test for the goBILDA 5203 6000 RPM shooter. */
@TeleOp(name = "Shooter Test", group = "Test")
public class ShooterTest extends LinearOpMode {
    @Override
    public void runOpMode() {
        // Configure this motor with the exact name "shooter".
        DcMotor shooter = hardwareMap.get(DcMotor.class, "shooter");
        shooter.setPower(0.0);
        shooter.setDirection(DcMotor.Direction.FORWARD);
        shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        // Removing power lets the flywheel coast down.
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        telemetry.addLine("Shooter Test ready - gamepad 1");
        telemetry.addLine("Hold A: +100% | Hold B: -100%");
        telemetry.addLine("Release or hold both: power off (coast)");
        telemetry.update();

        try {
            waitForStart();
            while (opModeIsActive()) {
                double power = 0.0;
                if (gamepad1.a && !gamepad1.b) {
                    power = 0.60;
                } else if (gamepad1.b && !gamepad1.a) {
                    power = -0.60;
                }
                shooter.setPower(power);
                telemetry.addData("Shooter power", "%.2f", power);
                telemetry.update();
                idle();
            }
        } finally {
            shooter.setPower(0.0);
        }
    }
}

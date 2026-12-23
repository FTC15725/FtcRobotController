package org.firstinspires.ftc.teamcode.autos;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@Autonomous(name = "Meet 1 Auto", group = "Autonomous")
public class meet1auto extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {
        // Initialize hardware map variables
        DcMotor frontLeftMotor = hardwareMap.get(DcMotor.class, "frontLeftMotor");
        DcMotor backLeftMotor = hardwareMap.get(DcMotor.class, "backLeftMotor");
        DcMotor frontRightMotor = hardwareMap.get(DcMotor.class, "frontRightMotor");
        DcMotor backRightMotor = hardwareMap.get(DcMotor.class, "backRightMotor");

        // Initialize subsystem with hardwareMap (uncomment/adjust if your constructor requires parameters)
        // shooterSubsystem shooter = new shooterSubsystem(hardwareMap);

        frontLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        // Drive forward at full power
        frontLeftMotor.setPower(0.4);
        frontRightMotor.setPower(0.4);
        backLeftMotor.setPower(0.4);
        backRightMotor.setPower(0.4);

        // Fixed: Use sleep() instead of wait()
        sleep(1000);

        // Stop motors
        frontLeftMotor.setPower(0);
        frontRightMotor.setPower(0);
        backLeftMotor.setPower(0);
        backRightMotor.setPower(0);
    }
}
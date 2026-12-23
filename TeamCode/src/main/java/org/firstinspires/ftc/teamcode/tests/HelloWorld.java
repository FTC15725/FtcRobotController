package org.firstinspires.ftc.teamcode.tests;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@Disabled
@Autonomous(name = "HelloWorld", group = "Tests")
public class HelloWorld extends OpMode {

    @Override
    public void init() {
        telemetry.addData("Hello", "World!");
    }

    @Override
    public void loop() {
        for (int i = 0; i < 5; i++) {
            telemetry.addData("Test: ", i);
        }
    }
}

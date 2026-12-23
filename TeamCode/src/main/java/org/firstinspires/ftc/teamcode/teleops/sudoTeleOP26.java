package org.firstinspires.ftc.teamcode.teleops;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.shooterSubsystem;

@TeleOp(name = "Dissension26-27V1", group = "TeleOps")
public class sudoTeleOP26 extends CommandOpMode {
    private Follower follower;
    private final shooterSubsystem shooter = new shooterSubsystem();

    private GamepadEx driverOp;
    private GamepadEx operatorOp;

    // Flywheel state & tuning
    private boolean flywheelRunning = false;
    private double flywheelPower = 0.74;

    private Servo stopperServo = null;
    private final double POSITION_A = 0.0;
    private final double POSITION_B = 1.0;

    // Heading-lock state
    private double lockedHeading = 0.0;
    private boolean wasTurning = false;
    private final double HEADING_LOCK_KP = 0.6;
    private final double TURN_DEADZONE = 0.05;

    @Override
    public void initialize() {
        follower = Constants.create(hardwareMap);
        shooter.init(hardwareMap);

        // stopperServo = hardwareMap.get(Servo.class, "stopperServo");
        // stopperServo.setPosition(POSITION_A);

        driverOp = new GamepadEx(gamepad1);
        operatorOp = new GamepadEx(gamepad2);

        // Runs once immediately when Play is pressed
        schedule(new InstantCommand(() -> {
            if (follower != null) {
                if (OpModeStorage.autonomousEndPose != null) {
                    follower.setPose(OpModeStorage.autonomousEndPose);
                }
                follower.startTeleopDrive(true); // true = robot-centric mode
                follower.update();
                lockedHeading = follower.getPose().getHeading();
            }
        }));

        // 1. Gamepad 2 Button Bindings
        operatorOp.getGamepadButton(GamepadKeys.Button.A)
                .whenPressed(new InstantCommand(() -> flywheelRunning = !flywheelRunning));

        operatorOp.getGamepadButton(GamepadKeys.Button.DPAD_UP)
                .whenPressed(new InstantCommand(() -> flywheelPower = Math.min(1.0, flywheelPower + 0.025)));

        operatorOp.getGamepadButton(GamepadKeys.Button.DPAD_DOWN)
                .whenPressed(new InstantCommand(() -> flywheelPower = Math.max(0.0, flywheelPower - 0.025)));

        // 2. Continuous Robot-Centric Drive with Active Heading Lock
        schedule(new RunCommand(() -> {
            double forward = -driverOp.getLeftY();
            double lateral = -driverOp.getLeftX();
            double rawTurn = -driverOp.getRightX() * 0.5;

            if (follower != null) {
                double turn;
                if (Math.abs(rawTurn) > TURN_DEADZONE) {
                    // Driver is actively turning the robot
                    turn = rawTurn;
                    wasTurning = true;
                } else {
                    // Driver released the turn stick: capture new heading once, then lock it
                    if (wasTurning) {
                        lockedHeading = follower.getPose().getHeading();
                        wasTurning = false;
                    }
                    double headingError = normalizeAngle(lockedHeading - follower.getPose().getHeading());
                    turn = headingError * HEADING_LOCK_KP;
                }

                follower.setTeleOpDrive(forward, lateral, turn, true);
                follower.update();
            }

            telemetry.addData("Locked Heading (deg)", Math.toDegrees(lockedHeading));
            telemetry.addData("Flywheel Running", flywheelRunning);
            telemetry.addData("Flywheel Power", flywheelPower);
            telemetry.update();
        }));

        // 3. Continuous Shooter, Indexer & Intake Loop
        schedule(new RunCommand(() -> {
            shooter.setFlywheelPower(flywheelRunning ? flywheelPower : 0.0);

            double indexerPower = operatorOp.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER)
                    - operatorOp.getTrigger(GamepadKeys.Trigger.LEFT_TRIGGER);
            shooter.setIndexerPower(indexerPower);

            double intakePower = gamepad2.right_bumper ? 1.0 : (gamepad2.left_bumper ? -1.0 : 0.0);
            shooter.setIntakePower(intakePower);
        }));
    }

    // Wraps angle error into [-pi, pi] so turning across 0/360 degrees takes the shortest path
    private double normalizeAngle(double angle) {
        while (angle > Math.PI) angle -= 2.0 * Math.PI;
        while (angle < -Math.PI) angle += 2.0 * Math.PI;
        return angle;
    }
}
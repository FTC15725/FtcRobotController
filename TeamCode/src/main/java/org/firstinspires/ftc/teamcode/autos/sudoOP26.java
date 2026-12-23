package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Dihsension", group = "Autonomous")
public class sudoOP26 extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 90);
    private final Pose shoot1 = poseFactory.of(57.485, 19.6649, 90);
    private final Pose flower1Start = poseFactory.of(57.485, 19.6649, 90);
    private final Pose flower1 = poseFactory.of(9.2699, 47.6927, 180);
    private final Pose point3Start = poseFactory.of(9.2699, 47.6927, 180);
    private final Pose point3 = poseFactory.of(15.419, 47.2943, 180);
    private final Pose point4 = poseFactory.of(7.9409, 46.2174, -171.8057);
    private final Pose shoot2Start = poseFactory.of(7.9409, 46.2174, 180);
    private final Pose shoot2 = poseFactory.of(57.7564, 105.7024, 270);
    private final Pose shoot2Control1 = poseFactory.of(21.4768, 112.7039, 0);
    private final Pose flower2Start = poseFactory.of(57.7564, 105.7024, 270);
    private final Pose flower2 = poseFactory.of(47.1499, 133.1904, 90);
    private final Pose point7Start = poseFactory.of(47.1499, 133.1904, 90);
    private final Pose point7 = poseFactory.of(47.2762, 128.3043, 90);
    private final Pose point8Start = poseFactory.of(47.2762, 128.3043, 90);
    private final Pose point8 = poseFactory.of(46.9998, 133.6201, 90);
    private final Pose shoot3Start = poseFactory.of(46.9998, 133.6201, 90);
    private final Pose shoot3 = poseFactory.of(58.0872, 105.7891, 270);
    private final Pose gotoParkingStopStart = poseFactory.of(58.0872, 105.7891, 270);
    private final Pose gotoParkingStop = poseFactory.of(9.2984, 106.2736, 270);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, shoot1()),
                follow(follower, flower1()),
                follow(follower, path3()),
                follow(follower, path4()),
                follow(follower, shoot2()),
                follow(follower, flower2()),
                follow(follower, path7()),
                follow(follower, path8()),
                follow(follower, shoot3()),
                follow(follower, gotoParkingStop())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path shoot1() {
        return Paths.line(start, shoot1).linear(start, shoot1);
    }

    public Path flower1() {
        return Paths.line(flower1Start, flower1).linear(flower1Start, flower1);
    }

    public Path path3() {
        return Paths.line(point3Start, point3).linear(point3Start, point3);
    }

    public Path path4() {
        return Paths.line(point3, point4).tangent();
    }

    public Path shoot2() {
        return Paths.curve(shoot2Start, shoot2Control1, shoot2).linear(shoot2Start, shoot2);
    }

    public Path flower2() {
        return Paths.line(flower2Start, flower2).linear(flower2Start, flower2);
    }

    public Path path7() {
        return Paths.line(point7Start, point7).linear(point7Start, point7);
    }

    public Path path8() {
        return Paths.line(point8Start, point8).linear(point8Start, point8);
    }

    public Path shoot3() {
        return Paths.line(shoot3Start, shoot3).linear(shoot3Start, shoot3);
    }

    public Path gotoParkingStop() {
        return Paths.line(gotoParkingStopStart, gotoParkingStop).linear(gotoParkingStopStart, gotoParkingStop);
    }
}

package org.firstinspires.ftc.teamcode.tests;

import android.util.Size;

import com.bylazar.camerastream.CameraStreamBuildMetaData;
import com.bylazar.camerastream.PanelsCameraStream;
import com.bylazar.panels.Panels;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

@TeleOp
public class visionTest extends LinearOpMode {

    private VisionPortal visionPortal;
    private AprilTagProcessor aprilTagProcessor;
    private TelemetryManager panelsTelemetry;

    private PanelsCameraStream cameraStream;

    @Override
    public void runOpMode() {
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
        cameraStream = PanelsCameraStream.INSTANCE;

        aprilTagProcessor = new AprilTagProcessor.Builder()
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .setDrawCubeProjection(true)
                .build();

        visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                .setCameraResolution(new Size(640, 480))
                .addProcessor(aprilTagProcessor)
                .enableLiveView(true)
                .build();

        panelsTelemetry.debug("status:", "init camera");
        panelsTelemetry.update();

        cameraStream.startStream(visionPortal, 60);

        while (!isStopRequested() && visionPortal.getCameraState() != VisionPortal.CameraState.STREAMING) {
            sleep(20);
        }

        waitForStart();

        while (opModeIsActive()) {
            List<AprilTagDetection> currentTags = aprilTagProcessor.getDetections();
            panelsTelemetry.debug("AprilTags Detected:" + currentTags.size());

            for (AprilTagDetection tag : currentTags) {
                if (tag.metadata != null) {
                    panelsTelemetry.debug(String.format(
                            "Tag ID %d | Range %.1f in | Bearing: %.1f deg | Yaw: %.1f deg",
                            tag.id, tag.ftcPose.range, tag.ftcPose.bearing, tag.ftcPose.yaw));
                } else {
                    panelsTelemetry.debug(String.format("Unknown Tag ID %d", tag.id));
                }
            }

            panelsTelemetry.update();
        }

        visionPortal.close();
    }
}

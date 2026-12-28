package org.firstinspires.ftc.teamcode;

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
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;


@Autonomous(name = "Down Basket (limelight)", group = "Autonomous")
public class LimelightAutoRed extends LinearOpMode {

    private Follower follower;
    private Limelight3A limelight;
    protected DcMotorEx leftLauncher, rightLauncher;
    protected DcMotor secondIntake;
    protected DcMotor intake;

    private LLResult llResult;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(79.7643, 8.6032, 90);
    private final Pose path1 = poseFactory.of(130.48, 22, 0);
    private final Pose path1Control1 = poseFactory.of(82.6646, 46.3522, 0);



    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                seeAprilTag(),
                shoot(),
                follow(follower, path1()),
                setEnd()
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        hardwareInit();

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



    public Path path1() {
        return Paths.curve(start,path1Control1, path1).linear(start, path1);
    }
    public Command shoot() {
        return sequential(
                // Turn launcher on
                waitMs(2000),
                instant(()-> {
                    leftLauncher.setVelocity(650);
                    rightLauncher.setVelocity(-650);
                }),
                waitMs(1000),

                instant(() -> {
                    secondIntake.setPower(1);
                    intake.setPower(-0.5);
                }),
                waitMs(230),
                instant(() -> {
                    secondIntake.setPower(0);
                    intake.setPower(0);
                }),
                waitMs(600),
                instant(() -> {
                    secondIntake.setPower(1);
                    intake.setPower(-0.5);
                }),
                waitMs(250),
                instant(() -> {
                    secondIntake.setPower(0);
                    intake.setPower(0);
                }),
                waitMs(600),
                instant(() -> {
                    secondIntake.setPower(1);
                    intake.setPower(-0.5);
                }),
                waitMs(1200),
                instant(() -> {
                    secondIntake.setPower(0);
                    intake.setPower(0);
                    leftLauncher.setPower(0.31);
                    rightLauncher.setPower(-0.31);
                }),
                waitMs(600),
                instant(() -> {
                    rightLauncher.setVelocity(0);
                    leftLauncher.setVelocity(0);
                })
        );
    }
    public Command setEnd() {
        return instant(() -> {
            BaseCodeTeleop.endPoint = path1;
        });
    }
    public Command seeAprilTag() {
        return sequential(
                race (
                infinite(()-> {
                    // only accepting red april tags
                    limelight.pipelineSwitch(0);
                    limelight.start();
                    //checking for tags
                    llResult = limelight.getLatestResult();
                    telemetry.addData("searching","for april tag");
                }),
                waitUntil(()->llResult != null && llResult.isValid())),
                instant(()-> {
                    telemetry.addData("tag","found");
                })
        );


    }
    public void hardwareInit() {
        limelight = hardwareMap.get(Limelight3A.class,"limelight");
        rightLauncher = hardwareMap.get(DcMotorEx.class,"rightLauncher");
        leftLauncher = hardwareMap.get(DcMotorEx.class,"leftLauncher");
        rightLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,new PIDFCoefficients(28,0,0,14.8));
        leftLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,new PIDFCoefficients(30,0,0,13.9));
        secondIntake = hardwareMap.get(DcMotor.class, "secondIntake");
        intake = hardwareMap.get(DcMotor.class,"intake");
    }
}

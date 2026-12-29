package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "LimelightAuto2", group = "Autonomous")
public class LimelightAuto2 extends LinearOpMode {

    //limelight variables


    //shooting variables
    protected DcMotorEx leftLauncher, rightLauncher;
    protected DcMotor intake;
    protected DcMotor secondintake;

    //pedro pathing variables
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose start = poseFactory.of(59.3949, 133.2129, 270);
    private final Pose point1 = poseFactory.of(10.1947, 114.4293, 0);
    private final Pose point1Control1 = poseFactory.of(65.8368, 109.9293, 0);
    private final Pose point2 = poseFactory.of(58.7679, 9.0464, 90);
    private final Pose point3 = poseFactory.of(9.83, 115.4534, 0);
    private final Pose point3Control1 = poseFactory.of(88.2914, 136.0118, 0);


    // Autonomous routines
    public Command tipRoutine() {
        return sequential(
                shoot(),
                follow(follower, path1()),
                endAuto()
        );
    }

    public Command stayRoutine() {
        return sequential(
                follow(follower, path2()),
                shoot(),
                follow(follower, path3()),
                endAuto()
        );
    }

    //run
    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(checkTip());
        schedule(tipRoutine());

        //loop
        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            //something with pedro pathing, don't mess with it
            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            //more pedro pathing
            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    //shooting
    public Command shoot() {
        return sequential(
        //getting launchers to start
        instant(() -> {
                    leftLauncher.setVelocity(650);
                            rightLauncher.setVelocity(-650);
                }),
        waitMs(1000),
        instant(() -> {
            secondintake.setPower(1);
            intake.setPower(-.5);
        }),
        waitMs(250),
        instant(() -> {
            secondintake.setPower(0);
            intake.setPower(0);
        }),
        waitMs(500),
        instant(() -> {
            secondintake.setPower(1);
            intake.setPower(-0.5);
        }),
        waitMs(250),
        instant(() -> {
            secondintake.setPower(0);
            intake.setPower(0);
        }),
        waitMs(500),
        instant(() -> {
            secondintake.setPower(1);
            intake.setPower(-.5);
        }),
        waitMs(250),
        instant(() -> {
            secondintake.setPower(0);
            intake.setPower(0);
        })
    );}

    //paths
    public Path path1() {
        return Paths.curve(start, point1Control1, point1).linear(start, point1);
    }
    public Path path2() {
        return Paths.line(start, point2).linear(start, point2);
    }
    public Path path3() {
        return Paths.curve(point2, point3Control1, point3).linear(point2, point3);
    }

    //initialization
    public void hardwareInit() {
        leftLauncher = hardwareMap.get(DcMotorEx.class, "leftLauncher");
        rightLauncher = hardwareMap.get(DcMotorEx.class,"leftLauncher");
        rightLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,new PIDFCoefficients(28,0,0,14.8));
        leftLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,new PIDFCoefficients(30,0,0,13.9));
        intake = hardwareMap.get(DcMotor.class, "intake");
        secondintake = hardwareMap.get(DcMotor.class, "secondintake");

    }

}
//package org.firstinspires.ftc.teamcode;
//import com.pedropathing.api.Paths;
//import com.qualcomm.hardware.limelightvision.LLResult;
//import com.qualcomm.hardware.limelightvision.Limelight3A;
//import com.pedropathing.api.PoseFactory;
//import com.pedropathing.follower.Follower;
//import com.pedropathing.math.Pose;
//import com.pedropathing.paths.Path;
//import com.pedropathing.ivy.Command;
//import com.pedropathing.ivy.Scheduler;
//import static com.pedropathing.ivy.Scheduler.schedule;
//import static com.pedropathing.ivy.commands.Commands.*;
//import static com.pedropathing.ivy.groups.Groups.race;
//import static com.pedropathing.ivy.groups.Groups.sequential;
//import static com.pedropathing.ivy.pedro.PedroCommands.follow;
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.Disabled;
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.util.ElapsedTime;
//
//import org.firstinspires.ftc.teamcode.pedro.Constants;
//
//@Disabled
//@Autonomous(name = "Down Basket (no more errors hopefully)", group = "Autonomous")
//public class apriltagseenisfalsefixed extends LinearOpMode {
//
//    private Follower follower;
//    private Limelight3A limelight;
//
//    protected DcMotor leftLauncher, rightLauncher;
//    protected DcMotor secondIntake;
//    protected DcMotor intake;
//    private static ElapsedTime myStopwatch = new ElapsedTime();
//
//    private LLResult llResult;
//    private boolean aprilTagSeen;
//    private boolean takingAction;
//
//    private final PoseFactory poseFactory = PoseFactory.degrees();
//
//    private final Pose start = poseFactory.of(79.7643, 8.6032, 90);
//    private final Pose path1 = poseFactory.of(130.48, 22, 0);
//    private final Pose path1Control1 = poseFactory.of(82.6646, 46.3522, 0);
//
//    private final Pose path2 = poseFactory.of(58.71, 8.9211, 270);
//
//    public Path path2() {
//        return Paths.line(start, path2).linear(start, path2);
//    }
//
//    private final Pose path3 = poseFactory.of(9.2931, 116.1024, 18.8134);
//    private final Pose path3Control1 = poseFactory.of(78.4661, 139.6689, 0);
//
//    public Path path3() {
//        return Paths.curve(path2, path3Control1, path3).reverseTangent();
//    }
//
//
//
//    // Autonomous routine
//    public Command autoRoutineTipped() {
//        return sequential(
//                shoot(),
//                follow(follower, path1()),
//                setEnd()
//        );
//    }
//
//    public Command autoRoutineStay() {
//        return sequential(
//                follow(follower, path2()),
//                shoot(),
//                follow(follower, path3()),
//                setEnd()
//        );
//    }
//
//    @Override
//    public void runOpMode() {
//        myStopwatch.reset();
//        Scheduler.reset();
//        follower = Constants.create(hardwareMap);
//        follower.setPose(start);
//        follower.update();
//        hardwareInit();
//        waitForStart();
//        //IMPORTANT!!!!!!!
//        schedule(seeAprilTag());
//
//
//        while (opModeIsActive()) {
//            follower.update();
//            Scheduler.execute();
//
//            telemetry.addData("x", follower.pose().x());
//            telemetry.addData("y", follower.pose().y());
//            telemetry.addData("heading", follower.pose().heading());
//
//            llResult = limelight.getLatestResult();
//
//            if (follower.currentPath() != null) {
//                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
//                telemetry.addData("Path number", follower.pathIndex());
//            }
//
//            }
//            if (takingAction == true && aprilTagSeen == true) {
//                autoRoutineTipped();
//                takingAction = false;
//            }
//            else if (takingAction == true && aprilTagSeen == false) {
//                autoRoutineStay();
//                takingAction = false;
//            }
//
//
//            telemetry.update();
//        }
//    }
//
//
//
//    public Path path1() {
//        return Paths.curve(start,path1Control1, path1).linear(start, path1);
//    }
//    public Command shoot() {
//        return sequential(
//                // Turn launcher on
//                waitMs(2000),
//                instant(()-> {
//                    leftLauncher.setPower(0.3);
//                    rightLauncher.setPower(-0.3);
//                }),
//                waitMs(1000),
//
//                instant(() -> {
//                    secondIntake.setPower(1);
//                    intake.setPower(-0.5);
//                }),
//                waitMs(230),
//                instant(() -> {
//                    secondIntake.setPower(0);
//                    intake.setPower(0);
//                }),
//                waitMs(600),
//                instant(() -> {
//                    secondIntake.setPower(1);
//                    intake.setPower(-0.5);
//                }),
//                waitMs(250),
//                instant(() -> {
//                    secondIntake.setPower(0);
//                    intake.setPower(0);
//                }),
//                waitMs(600),
//                instant(() -> {
//                    secondIntake.setPower(1);
//                    intake.setPower(-0.5);
//                }),
//                waitMs(1200),
//                instant(() -> {
//                    secondIntake.setPower(0);
//                    intake.setPower(0);
//                    leftLauncher.setPower(0.31);
//                    rightLauncher.setPower(-0.31);
//                }),
//                waitMs(600),
//                instant(() -> {
//                    rightLauncher.setPower(0);
//                    leftLauncher.setPower(0);
//                })
//        );
//    }
//    public Command setEnd() {
//        return instant(() -> {
//            BaseCodeTeleop.endPoint = path1;
//        });
//    }
//    public Command seeAprilTag() {
//        return sequential(
//                race(
//                        infinite(() -> {
//                            // only accepting red april tags
//                            limelight.pipelineSwitch(0);
//                            limelight.start();
//                            //checking for tags
//                            llResult = limelight.getLatestResult();
//                        }),
//                        waitUntil(() -> limelight.getLatestResult().isValid() || myStopwatch.milliseconds() > 20000)
//                ),
//                instant(() -> takingAction = true)),
//                instant(() -> {
//                    if(limelight.getLatestResult().isValid()){
//                        aprilTagSeen = true;
//                        telemetry.addData("April tag", "seen");
//                    } else {
//                        aprilTagSeen = false;
//                    }
//                });
//
//    }
//
//    public void hardwareInit() {
//        rightLauncher = hardwareMap.get(DcMotor.class,"rightLauncher");
//        leftLauncher = hardwareMap.get(DcMotor.class,"leftLauncher");
//        secondIntake = hardwareMap.get(DcMotor.class, "secondIntake");
//        intake = hardwareMap.get(DcMotor.class,"intake");
//        limelight = hardwareMap.get(Limelight3A.class, "limelight");
//    }
//}

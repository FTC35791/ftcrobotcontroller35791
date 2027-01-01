package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.*;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;

// this is a test
// everything here will be abstract while it's a WIP
// basically no actual code so we can map it out

@Autonomous(name = "limelight auto V4 red", group = "limelight auto")
public class LimelightAuto4Red extends LinearOpMode {
    protected DcMotorEx leftLauncher, rightLauncher;
    protected DcMotor intake;
    protected DcMotor secondintake;
    private LLResult llResult;

    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose start = poseFactory.of(59.3949, 133.2129, 270);
    private final Pose point1 = poseFactory.of(9.83, 115.4534, 180);
    private final Pose point1Control1 = poseFactory.of(65.8368, 109.9293, 180);
    private final Pose point2 = poseFactory.of(58.7679, 12, 90); // y was 9
    private final Pose point3Control1 = poseFactory.of(88.2914, 136.0118, 180);
    private final Pose point3 = poseFactory.of(9.83, 115.4534, 0);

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

    private static ElapsedTime myStopwatch = new ElapsedTime();

    private Limelight3A limelight;
    private boolean aprilTagSeen = false;
    private boolean takeAction = false;

    Command seeAprilTag() {
        return sequential(race(Command.build().setStart(() -> {
                            aprilTagSeen = false;
                            takeAction = false;
                            limelight.start();
                            telemetry.addData("limelight", "started");
                            limelight.pipelineSwitch(0);
                        }).setExecute(() -> {
                            llResult = limelight.getLatestResult();
                            if (llResult.isValid() && llResult != null) {
                                aprilTagSeen = true;
                            }
                            else if (!llResult.isValid() || llResult == null) {
                                aprilTagSeen = false;
                            }
                            telemetry.addData("apriltag", aprilTagSeen);
                        }).setDone(() -> {
                            return aprilTagSeen;
                        }).setEnd((endCondition) -> {
                            takeAction = true;
                        }),

                        Command.build().setStart(() -> {
                            myStopwatch.reset();
                        }).setDone(() -> {
                            return (myStopwatch.milliseconds() > 16000);
                        }).setEnd((endCondition) -> {
                            if (!llResult.isValid()) {
                            aprilTagSeen = false; }
                            takeAction = true;
                        })),
                conditional(() -> {return aprilTagSeen;},
                        instant(() -> {
                            schedule(tip_routine());
                        }),
                        instant(() -> {
                            schedule(noTip_routine());
                        })));
    }

    //if they tip it, we shoot right away
    public Command shoot() {
        return sequential(
                // Turn launcher on
                waitMs(10000),
                instant(()-> {
                    leftLauncher.setVelocity(650);
                    rightLauncher.setVelocity(-650);
                }),
                waitMs(1000),

                instant(() -> {
                    secondintake.setPower(1);
                    intake.setPower(-0.5);
                }),
                waitMs(230),
                instant(() -> {
                    secondintake.setPower(0);
                    intake.setPower(0);
                }),
                waitMs(600),
                instant(() -> {
                    secondintake.setPower(1);
                    intake.setPower(-0.5);
                }),
                waitMs(250),
                instant(() -> {
                    secondintake.setPower(0);
                    intake.setPower(0);
                }),
                waitMs(600),
                instant(() -> {
                    secondintake.setPower(1);
                    intake.setPower(-0.5);
                }),
                waitMs(1200),
                instant(() -> {
                    secondintake.setPower(0);
                    intake.setPower(0);
                }),
                waitMs(600),
                instant(() -> {
                    rightLauncher.setVelocity(0);
                    leftLauncher.setVelocity(0);
                })
        );
    }
    Command tip_park() {
        return follow(follower,parkPath1());
    }

    //if they don't we move to shoot
    Command noTip_toShoot() {
        return follow(follower,underHive());
        }
        //drive under the hive
    //we shoot here
    Command noTip_park() {
        return follow(follower,parkPath2());
                }
    //us going to park
    public Command endAuto() {
        return instant(() -> BaseCodeTeleop.endPoint = point3);}


    Command tip_routine(){ return sequential(shoot(),tip_park(),endAuto());}
    Command noTip_routine(){return sequential(noTip_toShoot(),shoot(),noTip_park(),endAuto());}

    public Path parkPath1() {
        return Paths.curve(start,point1Control1,point1).linear(start,point1);
    }

    public Path underHive() {
        return Paths.line(start,point2).linear(start,point2);
    }

    public Path parkPath2() {
        return Paths.curve(point2,point3Control1,point3).linear(point2,point3);
    }

    public void runOpMode() {
        hardwareInit();
        Scheduler.reset();
        waitForStart();
        schedule(seeAprilTag());
        limelight.pipelineSwitch(0);
        follower = Constants.create(hardwareMap);
        follower.setPose(start);

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();
            telemetry.update();
    }

    }
    public void hardwareInit() {
        leftLauncher = hardwareMap.get(DcMotorEx.class, "leftLauncher");
        rightLauncher = hardwareMap.get(DcMotorEx.class,"rightLauncher");
        rightLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,new PIDFCoefficients(28,0,0,14.8));
        leftLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,new PIDFCoefficients(30,0,0,13.9));
        intake = hardwareMap.get(DcMotor.class, "intake");
        secondintake = hardwareMap.get(DcMotor.class, "secondIntake");
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
}}
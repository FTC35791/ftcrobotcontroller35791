package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.*;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import static com.pedropathing.ivy.Scheduler.schedule;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

// this is a test
// everything here will be abstract while it's a WIP
// basically no actual code so we can map it out

public class LimelightAuto4 extends LinearOpMode {
    protected DcMotorEx leftLauncher, rightLauncher;
    protected DcMotor intake;
    protected DcMotor secondintake;

    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose start = poseFactory.of(59.3949, 133.2129, 270);
    private final Pose point1 = poseFactory.of(9.83, 115.4534, 0);
    private final Pose point1Control1 = poseFactory.of(65.8368, 109.9293, 0);
    private final Pose point2 = poseFactory.of(58.7679, 9.0464, 90);
    private final Pose point3Control1 = poseFactory.of(88.2914, 136.0118, 0);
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
                        }).setExecute(() -> {
                            if (limelight.getLatestResult().isValid()) {
                                aprilTagSeen = true;
                            }
                        }).setDone(() -> {
                            return aprilTagSeen;
                        }).setEnd((endCondition) -> {
                            takeAction = true;
                        }),

                        Command.build().setStart(() -> {
                            myStopwatch.reset();
                        }).setDone(() -> {
                            return (myStopwatch.milliseconds() > 20000);
                        }).setEnd((endCondition) -> {
                            aprilTagSeen = false;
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
    Command shoot() {
        return null;
    }
    Command tip_park() {
        return instant(() ->{
            parkPath1();
        });
    }

    //if they don't we move to shoot
    Command noTip_toShoot() {
        return instant(() ->{
            underHive();
        });
    } //drive under the hive
    //we shoot here
    Command noTip_park() {
        return instant(() -> {
            parkPath2();
                });}
    //us going to park
    public Command endAuto() {
        return instant(() -> BaseCodeTeleop.endPoint = point3);}


    Command tip_routine(){ return sequential(shoot(),tip_park());}
    Command noTip_routine(){return sequential(noTip_toShoot(),shoot(),noTip_park());}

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
    }
    public void hardwareInit() {
        leftLauncher = hardwareMap.get(DcMotorEx.class, "leftLauncher");
        rightLauncher = hardwareMap.get(DcMotorEx.class,"leftLauncher");
        rightLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,new PIDFCoefficients(28,0,0,14.8));
        leftLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,new PIDFCoefficients(30,0,0,13.9));
        intake = hardwareMap.get(DcMotor.class, "intake");
        secondintake = hardwareMap.get(DcMotor.class, "secondintake");
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

    }
}
package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.*;

import com.pedropathing.ivy.Command;
import static com.pedropathing.ivy.Scheduler.schedule;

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
                            schedule(tip_routine);
                        }),
                        instant(() -> {
                            schedule(noTip_routine);
                        })));
    }

    //if they tip it, we shoot right away
    Command shoot() {
        return null;
    }
    Command tip_park() {
        return null;
    }

    //if they don't we move to shoot
    Command noTip_toShoot() {
        return null;
    } //drive under the hive
    //we shoot here
    Command noTip_park() {
        return null;
    } //us going to park


    Command tip_routine = sequential(shoot(),tip_park());
    Command noTip_routine = sequential(noTip_toShoot(),shoot(),noTip_park());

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

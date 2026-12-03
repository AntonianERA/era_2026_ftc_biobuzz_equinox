package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@TeleOp(name="Driving", group="Linear OpMode")
//@Disabled
public class test4feildcentric extends LinearOpMode {

    // Declare OpMode members for each of the 4 motors.
    //Servos are 300 degrees. Use IntendedDegree/300
    private ElapsedTime runtime = new ElapsedTime();
    private DcMotorEx frontLeftDrive = null;
    private DcMotorEx backLeftDrive = null;
    private DcMotorEx frontRightDrive = null;
    private DcMotorEx backRightDrive = null;

    private DcMotor intake = null;
    private DcMotorEx outtake = null;
    CRServo outServo;
    double TPS = 0;
    double RPM_ADJUST = 2500;
    boolean outtakePower = false;
    GoBildaPinpointDriver con;

    double intakePower = 0;

    @Override
    public void runOpMode() {
        frontLeftDrive = hardwareMap.get(DcMotorEx.class, "front_left_drive");
        backLeftDrive = hardwareMap.get(DcMotorEx.class, "back_left_drive");
        frontRightDrive = hardwareMap.get(DcMotorEx.class, "front_right_drive");
        backRightDrive = hardwareMap.get(DcMotorEx.class, "back_right_drive");
        intake = hardwareMap.get(DcMotor.class, "intake");
        outtake = hardwareMap.get(DcMotorEx.class, "outtake");

        outServo = hardwareMap.get(CRServo.class, "load_Servo");
        con=hardwareMap.get(GoBildaPinpointDriver.class,"pins");

        frontLeftDrive.setDirection(DcMotorEx.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotorEx.Direction.REVERSE);
        frontRightDrive.setDirection(DcMotorEx.Direction.FORWARD);
        backRightDrive.setDirection(DcMotorEx.Direction.FORWARD);
        intake.setDirection(DcMotor.Direction.REVERSE);
        outtake.setDirection(DcMotorEx.Direction.FORWARD);
        frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Wait for the game to start (driver presses START)
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        runtime.reset();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            double botheading = con.getHeading(AngleUnit.RADIANS);


            boolean outtakeBoost = gamepad2.rightTriggerWasPressed();
            boolean outtakeSlow = gamepad2.rightBumperWasPressed();
            boolean outtakeOn = gamepad2.xWasPressed();
            boolean powerOut = gamepad2.b;

            //Max: 312 RPM
            if (gamepad1.left_trigger_pressed){
                intake.setPower(1);
            }
            else if (gamepad1.left_bumper){
                intake.setPower(-1);
            }
            else{
                intake.setPower(0);
            }

            if (outtakeBoost){
                RPM_ADJUST += 100;
            }
            else if (outtakeSlow){
                RPM_ADJUST -= 100;
            }
            //Limited to 3000 RPM
            if (RPM_ADJUST > 3000) {
                RPM_ADJUST = 3000;
            }
            //Minimum of 2000 RPM
            if (RPM_ADJUST < 2000) {
                RPM_ADJUST = 2000;
            }

            if (outtakeOn){
                outtakePower = !outtakePower;
            }
            if (outtakePower) {
                //Max: 6000 RPM; Pulses per rotation: 28; Pulses * RPM / 60
                TPS = 28 * RPM_ADJUST / 60;
            }
            else {
                TPS = 0;
            }

            double max;

            // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
            double axial   = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
            double lateral =  gamepad1.left_stick_x;
            double yaw     =  gamepad1.right_stick_x;
            double rotx = lateral*Math.cos(-botheading) - axial* Math.sin(-botheading);
            double roty = lateral*Math.sin(-botheading)+axial*Math.cos(-botheading);
            rotx = rotx*1.1;
            double denominator = Math.max(Math.abs(roty)+Math.abs(rotx)+Math.abs(yaw),1);



            // Combine the joystick requests for each axis-motion to determine each wheel's power.
            // Set up a variable for each drive wheel to save the power level for telemetry.

            double frontLeftPower = (roty + rotx + yaw) / denominator;
            double backLeftPower = (roty - rotx + yaw) / denominator;
            double frontRightPower = (roty - rotx - yaw) / denominator;
            double backRightPower = (roty + rotx - yaw) / denominator;

            // Normalize the values so no wheel power exceeds 100%
            // This ensures that the robot maintains the desired motion.
            max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
            max = Math.max(max, Math.abs(backLeftPower));
            max = Math.max(max, Math.abs(backRightPower));

            if (max > 1.0) {
                frontLeftPower  /= max;
                frontRightPower /= max;
                backLeftPower   /= max;
                backRightPower  /= max;
            }

            // This is test code:
            //
            // Uncomment the following code to test your motor directions.
            // Each button should make the corresponding motor run FORWARD.
            //   1) First get all the motors to take to correct positions on the robot
            //      by adjusting your Robot Configuration if necessary.
            //   2) Then make sure they run in the correct direction by modifying the
            //      the setDirection() calls above.
            // Once the correct motors move in the correct direction re-comment this code.

            /*
            frontLeftPower  = gamepad1.x ? 1.0 : 0.0;  // X gamepad
            backLeftPower   = gamepad1.a ? 1.0 : 0.0;  // A gamepad
            frontRightPower = gamepad1.y ? 1.0 : 0.0;  // Y gamepad
            backRightPower  = gamepad1.b ? 1.0 : 0.0;  // B gamepad
            */

            // Send calculated power to wheels
            frontLeftDrive.setPower(frontLeftPower);
            frontRightDrive.setPower(frontRightPower);
            backLeftDrive.setPower(backLeftPower);
            backRightDrive.setPower(backRightPower);
            outtake.setVelocity(TPS);


            //Loading Servo
            if(powerOut){
                outServo.setPower(-0.3);
            }
            else{
                outServo.setPower(0);
            }

            // Show the elapsed game time and wheel power.
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);
            telemetry.addData("Outtake RPM", (outtake.getVelocity() / 28) * 60);
            telemetry.addData("Outtake Current (mA)", outtake.getCurrent(CurrentUnit.MILLIAMPS));
            telemetry.addData("Outtake Voltage", outtake.getPower());

            telemetry.addData("Front Left Velocity", frontLeftDrive.getVelocity());
            telemetry.addData("Front Right Velocity", frontRightDrive.getVelocity());
            telemetry.addData("Back Left Velocity", backLeftDrive.getVelocity());
            telemetry.addData("Back Right Velocity", backRightDrive.getVelocity());

            // Version Number; Competition #, Iteration #
            telemetry.addData("Version", 1.0);
            telemetry.update();
        }
    }
}
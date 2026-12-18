## TeamCode Module

Welcome!

This module, TeamCode, is the place where you will write/paste the code for your team's
robot controller App. This module is currently empty (a clean slate) but the
process for adding OpModes is straightforward.

## Creating your own OpModes

The easiest way to create your own OpMode is to copy a Sample OpMode and make it your own.

Sample opmodes exist in the FtcRobotController module.
To locate these samples, find the FtcRobotController module in the "Project/Android" tab.

Expand the following tree elements:
 FtcRobotController/java/org.firstinspires.ftc.robotcontroller/external/samples

### Naming of Samples

To gain a better understanding of how the samples are organized, and how to interpret the
naming system, it will help to understand the conventions that were used during their creation.

These conventions are described (in detail) in the sample_conventions.md file in this folder.

To summarize: A range of different samples classes will reside in the java/external/samples.
The class names will follow a naming convention which indicates the purpose of each class.
The prefix of the name will be one of the following:

Basic:  	This is a minimally functional OpMode used to illustrate the skeleton/structure
            of a particular style of OpMode.  These are bare bones examples.

Sensor:    	This is a Sample OpMode that shows how to use a specific sensor.
            It is not intended to drive a functioning robot, it is simply showing the minimal code
            required to read and display the sensor values.

Robot:	    This is a Sample OpMode that assumes a simple two-motor (differential) drive base.
            It may be used to provide a common baseline driving OpMode, or
            to demonstrate how a particular sensor or concept can be used to navigate.

Concept:	This is a sample OpMode that illustrates performing a specific function or concept.
            These may be complex, but their operation should be explained clearly in the comments,
            or the comments should reference an external doc, guide or tutorial.
            Each OpMode should try to only demonstrate a single concept so they are easy to
            locate based on their name.  These OpModes may not produce a drivable robot.

After the prefix, other conventions will apply:

* Sensor class names are constructed as:    Sensor - Company - Type
* Robot class names are constructed as:     Robot - Mode - Action - OpModetype
* Concept class names are constructed as:   Concept - Topic - OpModetype

Once you are familiar with the range of samples available, you can choose one to be the
basis for your own robot.  In all cases, the desired sample(s) needs to be copied into
your TeamCode module to be used.

This is done inside Android Studio directly, using the following steps:

 1) Locate the desired sample class in the Project/Android tree.

 2) Right click on the sample class and select "Copy"

 3) Expand the  TeamCode/java folder

 4) Right click on the org.firstinspires.ftc.teamcode folder and select "Paste"

 5) You will be prompted for a class name for the copy.
    Choose something meaningful based on the purpose of this class.
    Start with a capital letter, and remember that there may be more similar classes later.

Once your copy has been created, you should prepare it for use on your robot.
This is done by adjusting the OpMode's name, and enabling it to be displayed on the
Driver Station's OpMode list.

Each OpMode sample class begins with several lines of code like the ones shown below:

```
 @TeleOp(name="Template: Linear OpMode", group="Linear Opmode")
 @Disabled
```

The name that will appear on the driver station's "opmode list" is defined by the code:
 ``name="Template: Linear OpMode"``
You can change what appears between the quotes to better describe your opmode.
The "group=" portion of the code can be used to help organize your list of OpModes.

As shown, the current OpMode will NOT appear on the driver station's OpMode list because of the
  ``@Disabled`` annotation which has been included.
This line can simply be deleted , or commented out, to make the OpMode visible.



## ADVANCED Multi-Team App management:  Cloning the TeamCode Module

In some situations, you have multiple teams in your club and you want them to all share
a common code organization, with each being able to *see* the others code but each having
their own team module with their own code that they maintain themselves.

In this situation, you might wish to clone the TeamCode module, once for each of these teams.
Each of the clones would then appear along side each other in the Android Studio module list,
together with the FtcRobotController module (and the original TeamCode module).

Selective Team phones can then be programmed by selecting the desired Module from the pulldown list
prior to clicking to the green Run arrow.

Warning:  This is not for the inexperienced Software developer.
You will need to be comfortable with File manipulations and managing Android Studio Modules.
These changes are performed OUTSIDE of Android Studios, so close Android Studios before you do this.
 
Also.. Make a full project backup before you start this :)

To clone TeamCode, do the following:

Note: Some names start with "Team" and others start with "team".  This is intentional.

1)  Using your operating system file management tools, copy the whole "TeamCode"
    folder to a sibling folder with a corresponding new name, eg: "Team0417".

2)  In the new Team0417 folder, delete the TeamCode.iml file.

3)  the new Team0417 folder, rename the "src/main/java/org/firstinspires/ftc/teamcode" folder
    to a matching name with a lowercase 'team' eg:  "team0417".

4)  In the new Team0417/src/main folder, edit the "AndroidManifest.xml" file, change the line that contains
         package="org.firstinspires.ftc.teamcode"
    to be
         package="org.firstinspires.ftc.team0417"

5)  Add:    include ':Team0417' to the "/settings.gradle" file.
    
6)  Open up Android Studios and clean out any old files by using the menu to "Build/Clean Project""

@com.qualcomm.robotcore.eventloop.opmode.TeleOp (name = "BioBuzz TeleOp 0.1", group = "1. TELEOP")
public class bioBuzzTeleOp extends LinearOpMode {

    public static double SLOW_MODE_SPEED = 0.45;
    public static double NORMAL_MODE_SPEED = 1.00; // 100% de velocidad en chasis
    public static double SHOOTER_POWER = 0.50;
    public static double SHOOTER_STEP = 0.06;
    public static double STRAFE_MULTIPLIER = 1.0;
    public static double ACCEL_LIMIT = 10.0;
    public static double DEADZONE = 0.05;

    public static double AXON_POS_START = 0.25;
    public static double AXON_POS_END = 0.5;

    public static boolean INVERT_STRAFE = true;
    public static boolean INVERT_ROTATE = true;
    public static boolean INVERT_DRIVE = true;

    private final ElapsedTime loopTimer = new ElapsedTime();
    private DcMotorEx frontLeft, frontRight, backLeft, backRight;
    private DcMotorEx shooter1, shooter2;
    private DcMotor intake, transfer;
    private ServoImplEx axonServo;

    private boolean prevDpadLeft = false;
    private boolean prevDpadRight = false;

    private double smoothFl = 0.0, smoothBl = 0.0, smoothFr = 0.0, smoothBr = 0.0;

    @Override
    public void runOpMode() {
        frontLeft  = hardwareMap.get(DcMotorEx.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
        backLeft   = hardwareMap.get(DcMotorEx.class, "backLeft");
        backRight  = hardwareMap.get(DcMotorEx.class, "backRight");

        shooter1 = getMotorExSafe("shooter1");
        if (shooter1 == null) shooter1 = getMotorExSafe("shooter");
        shooter2 = getMotorExSafe("shooter2");

        intake = getMotorSafe("intake");
        transfer = getMotorSafe("transfer");
        axonServo = getServoImplExSafe("axonServo");

        frontLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        for (DcMotorEx m : new DcMotorEx[]{frontLeft, frontRight, backLeft, backRight}) {
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            m.setPower(0.0);
        }

        if (shooter1 != null) {
            shooter1.setDirection(DcMotorSimple.Direction.FORWARD);
            shooter1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            shooter1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            shooter1.setPower(0.0);
        }
        if (shooter2 != null) {
            shooter2.setDirection(DcMotorSimple.Direction.FORWARD);
            shooter2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            shooter2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            shooter2.setPower(0.0);
        }

        if (intake != null) {
            intake.setDirection(DcMotorSimple.Direction.FORWARD);
            intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            intake.setPower(0.0);
        }
        if (transfer != null) {
            transfer.setDirection(DcMotorSimple.Direction.FORWARD);
            transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            transfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            transfer.setPower(0.0);
        }

        telemetry.addLine("=== BIOBUZZ TELEOP 100% CHASIS ===");
        telemetry.addData("S1:%s S2:%s In:%s Tr:%s Sv:%s",
                shooter1 != null ? "OK" : "NULL",
                shooter2 != null ? "OK" : "NULL",
                intake != null ? "OK" : "NULL",
                transfer != null ? "OK" : "NULL",
                axonServo != null ? "OK" : "NULL");
        telemetry.update();

        waitForStart();
        loopTimer.reset();

        while (opModeIsActive()) {
            double dt = Math.max(0.001, Math.min(0.1, loopTimer.seconds()));
            loopTimer.reset();
            double loopHz = dt > 0 ? 1.0 / dt : 60.0;

            // 1. CHASSIS MECANUM AL 100%
            double rawDrive = -gamepad1.left_stick_y;
            double rawStrafe = gamepad1.left_stick_x;
            double rawRotate = gamepad1.right_stick_x;

            double drive = Math.abs(rawDrive) > DEADZONE ? rawDrive : 0.0;
            double strafe = (Math.abs(rawStrafe) > DEADZONE ? rawStrafe : 0.0) * STRAFE_MULTIPLIER;
            double rotate = Math.abs(rawRotate) > DEADZONE ? rawRotate : 0.0;

            if (INVERT_STRAFE) strafe = -strafe;
            if (INVERT_ROTATE) rotate = -rotate;
            if (INVERT_DRIVE) drive = -drive;

            double speed = gamepad1.left_bumper ? SLOW_MODE_SPEED : NORMAL_MODE_SPEED;

            double frontLeftPower  = drive + strafe + rotate;
            double frontRightPower = drive - strafe - rotate;
            double backLeftPower   = drive - strafe + rotate;
            double backRightPower  = drive + strafe - rotate;

            double max = Math.max(1.0, Math.max(
                    Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                    Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
            ));

            double targetFl = (frontLeftPower / max) * speed;
            double targetFr = (frontRightPower / max) * speed;
            double targetBl = (backLeftPower / max) * speed;
            double targetBr = (backRightPower / max) * speed;

            double maxStep = ACCEL_LIMIT * dt;
            smoothFl = Range.clip(targetFl, smoothFl - maxStep, smoothFl + maxStep);
            smoothFr = Range.clip(targetFr, smoothFr - maxStep, smoothFr + maxStep);
            smoothBl = Range.clip(targetBl, smoothBl - maxStep, smoothBl + maxStep);
            smoothBr = Range.clip(targetBr, smoothBr - maxStep, smoothBr + maxStep);

            frontLeft.setPower(smoothFl);
            frontRight.setPower(smoothFr);
            backLeft.setPower(smoothBl);
            backRight.setPower(smoothBr);

            // 2. SHOOTER (RB o RT): shooter1 atrás (-shooterPow), shooter2 adelante (+shooterPow)
            boolean shooterActive = gamepad1.right_bumper || gamepad1.right_trigger > 0.15;

            boolean dpadLeftPressed = gamepad1.dpad_left && !prevDpadLeft;
            boolean dpadRightPressed = gamepad1.dpad_right && !prevDpadRight;
            prevDpadLeft = gamepad1.dpad_left;
            prevDpadRight = gamepad1.dpad_right;

            if (dpadLeftPressed) {
                SHOOTER_POWER = Range.clip(SHOOTER_POWER - SHOOTER_STEP, 0.0, 1.0);
            } else if (dpadRightPressed) {
                SHOOTER_POWER = Range.clip(SHOOTER_POWER + SHOOTER_STEP, 0.0, 0.75);
            }

            double shooterPow = shooterActive ? SHOOTER_POWER : 0.0;
            if (shooter1 != null) shooter1.setPower(-shooterPow);
            if (shooter2 != null) shooter2.setPower(shooterPow);

            // 3. INTAKE Y TRANSFER (LT = adelante, B = reversa)
            double intakePow = 0.0;
            double transferPow = 0.0;

            if (gamepad1.left_trigger > 0.1) {
                intakePow = 1.0;
                transferPow = 1.0;
            } else if (gamepad1.b) {
                intakePow = -1.0;
                transferPow = -1.0;
            } else if (gamepad1.dpad_up) {
                transferPow = 1.0;
            } else if (gamepad1.dpad_down) {
                transferPow = -1.0;
            }

            if (intake != null) intake.setPower(intakePow);
            if (transfer != null) transfer.setPower(transferPow);

            // 4. SERVO AXON (A = posición inicial, X = posición final)
            if (axonServo != null) {
                if (gamepad1.a) {
                    axonServo.setPosition(AXON_POS_START);
                } else if (gamepad1.x) {
                    axonServo.setPosition(AXON_POS_END);
                }
            }

            telemetry.addData("[SISTEMA]", String.format(Locale.US, "%.0f Hz | Spd: %.2f", loopHz, speed));
            telemetry.addData("[DEV]", "S1:%s S2:%s In:%s Tr:%s Sv:%s",
                    shooter1 != null ? "1" : "0",
                    shooter2 != null ? "1" : "0",
                    intake != null ? "1" : "0",
                    transfer != null ? "1" : "0",
                    axonServo != null ? "1" : "0");
            telemetry.addData("[SHOOTER]", "Act:%s Pow:%.2f (S1 - / S2 +)", shooterActive ? "SI" : "NO", SHOOTER_POWER);
            telemetry.addData("[INTAKE/TR]", "In:%.2f Tr:%.2f", intakePow, transferPow);
            telemetry.update();
        }

        if (shooter1 != null) shooter1.setPower(0.0);
        if (shooter2 != null) shooter2.setPower(0.0);
        if (intake != null) intake.setPower(0.0);
        if (transfer != null) transfer.setPower(0.0);
    }

    private DcMotorEx getMotorExSafe(String name) {
        try {
            return hardwareMap.get(DcMotorEx.class, name);
        } catch (Exception e) {
            return null;
        }
    }

    private DcMotor getMotorSafe(String name) {
        try {
            return hardwareMap.get(DcMotor.class, name);
        } catch (Exception e) {
            return null;
        }
    }

    private ServoImplEx getServoImplExSafe(String name) {
        try {
            return hardwareMap.get(ServoImplEx.class, name);
        } catch (Exception e) {
            return null;
        }
    }
}
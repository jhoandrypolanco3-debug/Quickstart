package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.Locale;

@Configurable // constants show up in Panels -> Configurables
@TeleOp(name = "BioBuzz TeleOp 0.1", group = "1. TELEOP")
public class BioBuzzTeleOp extends LinearOpMode {

    public static double SLOW_MODE_SPEED = 0.45;
    public static double NORMAL_MODE_SPEED = 1.00; // 100% de velocidad en chasis
    public static double STRAFE_MULTIPLIER = 1.0;
    public static double ACCEL_LIMIT = 10.0;
    public static double DEADZONE = 0.05;

    // Axon gate between intake and shooter. CLOSED stops balls from reaching the shooter.
    // Swap these two numbers if the gate moves the opposite way.
    public static double AXON_CLOSED = 0.5;
    public static double AXON_OPEN = 0;

    public static double INTAKE_POWER = 1.0;  // left trigger: pick up balls
    public static double SHOOT_FEED_POWER = 0.5;  // left bumper (hold): feed balls into the shooter

    public static boolean INVERT_STRAFE = true;
    public static boolean INVERT_ROTATE = true;
    public static boolean INVERT_DRIVE = true;

    // Shooter values live in ShooterConstants (shared with the Shooter PIDF Tuner).

    private boolean wasReady = false;
    private PIDFCoefficients appliedS1Pidf, appliedS2Pidf;

    private final ElapsedTime loopTimer = new ElapsedTime();
    private DcMotorEx frontLeft, frontRight, backLeft, backRight;
    private DcMotorEx shooter1, shooter2;
    private DcMotor intake, transfer;
    private ServoImplEx axonServo;

    private boolean prevDpadLeft = false;
    private boolean prevRightBumper = false;
    private boolean shooterOn = false;
    private Telemetry tele; // Driver Station + Panels
    private boolean prevDpadRight = false;

    private double smoothFl = 0.0, smoothBl = 0.0, smoothFr = 0.0, smoothBr = 0.0;

    @Override
    public void runOpMode() {
        tele = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);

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

        // Directions and PIDF come from ShooterConstants.
        if (shooter1 != null) {
            appliedS1Pidf = ShooterConstants.s1Pidf();
            setupShooterMotor(shooter1, ShooterConstants.s1Direction(), appliedS1Pidf);
        }
        if (shooter2 != null) {
            appliedS2Pidf = ShooterConstants.s2Pidf();
            setupShooterMotor(shooter2, ShooterConstants.s2Direction(), appliedS2Pidf);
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

        tele.addLine("=== BIOBUZZ TELEOP ===");
        tele.addData("Devices", "Shooter1:%s Shooter2:%s Intake:%s Transfer:%s Servo:%s",
                shooter1 != null ? "OK" : "MISSING",
                shooter2 != null ? "OK" : "MISSING",
                intake != null ? "OK" : "MISSING",
                transfer != null ? "OK" : "MISSING",
                axonServo != null ? "OK" : "MISSING");
        tele.update();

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

            // Slow drive moved to the left stick button, because LB now runs the intake.
            double speed = gamepad1.left_stick_button ? SLOW_MODE_SPEED : NORMAL_MODE_SPEED;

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

            // 2. SHOOTER DE DOS RUEDAS con PIDF (RB o RT = girar a velocidad)
            // RB toggles the shooter: on = target velocity, off = velocity 0.
            if (gamepad1.right_bumper && !prevRightBumper) shooterOn = !shooterOn;
            prevRightBumper = gamepad1.right_bumper;
            boolean shooterActive = shooterOn;

            boolean dpadLeftPressed = gamepad1.dpad_left && !prevDpadLeft;
            boolean dpadRightPressed = gamepad1.dpad_right && !prevDpadRight;
            prevDpadLeft = gamepad1.dpad_left;
            prevDpadRight = gamepad1.dpad_right;

            // dpad left/right moves both wheels together, so the spin difference stays the same.
            double rpmChange = 0.0;
            if (dpadLeftPressed) rpmChange = -ShooterConstants.RPM_STEP;
            else if (dpadRightPressed) rpmChange = ShooterConstants.RPM_STEP;
            if (rpmChange != 0.0) {
                ShooterConstants.S1_TARGET_RPM = Range.clip(ShooterConstants.S1_TARGET_RPM + rpmChange, 0.0, ShooterConstants.MAX_RPM);
                ShooterConstants.S2_TARGET_RPM = Range.clip(ShooterConstants.S2_TARGET_RPM + rpmChange, 0.0, ShooterConstants.MAX_RPM);
            }

            // Send new PIDF to the hub if it was changed in Panels.
            if (shooter1 != null && !ShooterConstants.samePidf(appliedS1Pidf, ShooterConstants.s1Pidf())) {
                appliedS1Pidf = ShooterConstants.s1Pidf();
                shooter1.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, appliedS1Pidf);
            }
            if (shooter2 != null && !ShooterConstants.samePidf(appliedS2Pidf, ShooterConstants.s2Pidf())) {
                appliedS2Pidf = ShooterConstants.s2Pidf();
                shooter2.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, appliedS2Pidf);
            }

            // setVelocity() uses the hub's PIDF: target RPM when on, 0 when off.
            double s1Target = shooterActive ? ShooterConstants.S1_TARGET_RPM : 0.0;
            double s2Target = shooterActive ? ShooterConstants.S2_TARGET_RPM : 0.0;
            if (shooter1 != null) shooter1.setVelocity(ShooterConstants.rpmToTicks(s1Target));
            if (shooter2 != null) shooter2.setVelocity(ShooterConstants.rpmToTicks(s2Target));

            double s1Rpm = shooter1 != null ? ShooterConstants.ticksToRpm(shooter1.getVelocity()) : 0.0;
            double s2Rpm = shooter2 != null ? ShooterConstants.ticksToRpm(shooter2.getVelocity()) : 0.0;
            boolean shooterReady = shooterActive
                    && (shooter1 != null || shooter2 != null)
                    && (shooter1 == null || Math.abs(ShooterConstants.S1_TARGET_RPM - s1Rpm) <= ShooterConstants.READY_TOLERANCE_RPM)
                    && (shooter2 == null || Math.abs(ShooterConstants.S2_TARGET_RPM - s2Rpm) <= ShooterConstants.READY_TOLERANCE_RPM);
            // Short rumble the moment both wheels reach speed, so the driver knows to shoot.
            if (shooterReady && !wasReady) gamepad1.rumble(150);
            wasReady = shooterReady;

            // 3. INTAKE Y TRANSFER
            //    LB (hold) = SHOOT: gate opens and balls feed at half speed. Release = gate closes.
            //    LT = intake in (full, gate stays closed), RT = reverse.
            double intakePow = 0.0;
            double transferPow = 0.0;
            boolean shooting = gamepad1.left_bumper;

            if (shooting) {
                intakePow = SHOOT_FEED_POWER;
                transferPow = SHOOT_FEED_POWER;
            } else if (gamepad1.left_trigger > 0.1) {
                intakePow = INTAKE_POWER;
                transferPow = INTAKE_POWER;
            } else if (gamepad1.right_trigger > 0.1) {
                intakePow = -INTAKE_POWER;
                transferPow = -INTAKE_POWER;
            } else if (gamepad1.dpad_up && (shooterReady || !ShooterConstants.FEED_ONLY_WHEN_READY)) {
                transferPow = 1.0;
            } else if (gamepad1.dpad_down) {
                transferPow = -1.0;
            }

            if (intake != null) intake.setPower(intakePow);
            if (transfer != null) transfer.setPower(transferPow);

            // 4. AXON GATE: open only while LB is held, closed the rest of the time.
            if (axonServo != null) {
                axonServo.setPosition(shooting ? AXON_OPEN : AXON_CLOSED);
            }

            tele.addData("[SYSTEM]", String.format(Locale.US, "%.0f Hz | Speed: %.2f", loopHz, speed));
            tele.addData("[DEVICES]", "S1:%s S2:%s Intake:%s Transfer:%s Servo:%s",
                    shooter1 != null ? "OK" : "MISSING",
                    shooter2 != null ? "OK" : "MISSING",
                    intake != null ? "OK" : "MISSING",
                    transfer != null ? "OK" : "MISSING",
                    axonServo != null ? "OK" : "MISSING");
            tele.addData("[SHOOTER]", "On:%s  READY:%s",
                    shooterActive ? "YES" : "NO", shooterReady ? "YES" : "NO");
            // Plain numbers so Panels can graph them.
            if (shooter1 != null) {
                tele.addData("S1 Target", s1Target);
                tele.addData("S1 Velocity", s1Rpm);
            }
            if (shooter2 != null) {
                tele.addData("S2 Target", s2Target);
                tele.addData("S2 Velocity", s2Rpm);
            }
            tele.addData("[INTAKE]", "Intake:%.2f  Transfer:%.2f", intakePow, transferPow);
            tele.update();
        }

        if (shooter1 != null) shooter1.setPower(0.0);
        if (shooter2 != null) shooter2.setPower(0.0);
        if (intake != null) intake.setPower(0.0);
        if (transfer != null) transfer.setPower(0.0);
    }

    private void setupShooterMotor(DcMotorEx motor, DcMotorSimple.Direction direction, PIDFCoefficients pidf) {
        motor.setDirection(direction);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidf);
        motor.setPower(0.0);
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


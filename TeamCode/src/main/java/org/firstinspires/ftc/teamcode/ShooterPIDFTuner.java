package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.Telemetry;


/**
 * DEBUG: ajustar el PIDF del shooter de dos ruedas en vivo.
 * Shooter PIDF tuner. Only the shooter runs; the chassis does not move.
 *
 * Each wheel has its own P, I, D, F and target RPM, so the top and bottom wheels
 * can be tuned separately. All values live in ShooterConstants, shared with BioBuzzTeleOp.
 *
 * TWO WAYS TO CHANGE THE VALUES (both work at the same time):
 *   1. PANELS (laptop on the robot's Wi-Fi): open http://192.168.43.1:8001,
 *      go to Configurables -> ShooterConstants and edit S1_P, S2_F, S1_TARGET_RPM, ...
 *      Graph "S1 Velocity" / "S2 Velocity" against "S1 Target" / "S2 Target".
 *   2. GAMEPAD 1:
 *        Y            shooter on / off
 *        X            choose wheel to edit: S1 -> S2 -> AMBAS (both)
 *        Dpad up/down choose value: P, I, D, F, RPM
 *        Dpad right/left  raise / lower that value
 *        RB / LB      step x10 / step /10
 *        A (hold)     feed a ball (intake + transfer)
 *        B (hold)     reverse intake + transfer
 *
 * When happy, copy the numbers into ShooterConstants.java so they stay after a restart.
 */
@Configurable
@TeleOp(name = "DEBUG Shooter PIDF Tuner", group = "9. DEBUG")
public class ShooterPIDFTuner extends LinearOpMode {

    // ===== Editable in Panels (public static, not final) =====
    public static boolean SHOOTER_ON = false;

    // P, I, D, F, target RPM and directions live in ShooterConstants (shared with BioBuzzTeleOp).

    private static final String[] PARAMS = {"P", "I", "D", "F", "RPM"};
    private static final String[] WHEEL_NAMES = {"S1", "S2", "BOTH"};

    private final DcMotorEx[] motors = new DcMotorEx[2];
    private DcMotor intake, transfer;
    private Telemetry tele; // goes to both the Driver Station and Panels

    private final double[] steps = {0.1, 0.01, 0.1, 0.5, 100.0};
    // Last P, I, D, F sent to each hub motor, to notice changes made in Panels.
    private final double[][] applied = new double[2][4];

    private int selectedParam = 0;
    private int selectedWheel = 2; // start editing both

    // Button edge detection
    private boolean prevY, prevX, prevUp, prevDown, prevLeft, prevRight, prevRb, prevLb;

    @Override
    public void runOpMode() {
        tele = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);

        motors[0] = getMotorExSafe("shooter1");
        if (motors[0] == null) motors[0] = getMotorExSafe("shooter");
        motors[1] = getMotorExSafe("shooter2");
        intake = getMotorSafe("intake");
        transfer = getMotorSafe("transfer");

        // Same directions as BioBuzzTeleOp, from ShooterConstants.
        DcMotorSimple.Direction[] directions = {ShooterConstants.s1Direction(), ShooterConstants.s2Direction()};
        for (int w = 0; w < 2; w++) {
            DcMotorEx m = motors[w];
            if (m == null) continue;
            m.setDirection(directions[w]);
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            m.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            m.setPower(0.0);
            applyPidf(w);
        }

        for (DcMotor m : new DcMotor[]{intake, transfer}) {
            if (m == null) continue;
            m.setDirection(DcMotorSimple.Direction.FORWARD);
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }


        SHOOTER_ON = true;

        waitForStart();

        while (opModeIsActive()) {
            handleButtons();

            // Apply P, I, D, F again only if they changed (gamepad or Panels).
            for (int w = 0; w < 2; w++) {
                if (pidfChanged(w)) applyPidf(w);
            }

            // Shooter
            for (int w = 0; w < 2; w++) {
                DcMotorEx m = motors[w];
                if (m == null) continue;
                if (SHOOTER_ON) m.setVelocity(rpmToTicks(get(w, 4)));
                else m.setPower(0.0);
            }

            // Feed to test real shots
            double feed = gamepad1.a ? 1.0 : (gamepad1.b ? -1.0 : 0.0);
            if (intake != null) intake.setPower(feed);
            if (transfer != null) transfer.setPower(feed);

            double[] rpm = new double[2];
            for (int w = 0; w < 2; w++) {
                rpm[w] = motors[w] != null ? ticksToRpm(motors[w].getVelocity()) : 0.0;
            }

            showTelemetry(rpm);
        }

        SHOOTER_ON = false;
        for (DcMotorEx m : motors) if (m != null) m.setPower(0.0);
        if (intake != null) intake.setPower(0.0);
        if (transfer != null) transfer.setPower(0.0);
    }

    // ---- Values by index: wheel 0 = S1, 1 = S2; param 0=P 1=I 2=D 3=F 4=RPM ----

    private static double get(int wheel, int param) {
        if (wheel == 0) {
            switch (param) {
                case 0: return ShooterConstants.S1_P;
                case 1: return ShooterConstants.S1_I;
                case 2: return ShooterConstants.S1_D;
                case 3: return ShooterConstants.S1_F;
                default: return ShooterConstants.S1_TARGET_RPM;
            }
        }
        switch (param) {
            case 0: return ShooterConstants.S2_P;
            case 1: return ShooterConstants.S2_I;
            case 2: return ShooterConstants.S2_D;
            case 3: return ShooterConstants.S2_F;
            default: return ShooterConstants.S2_TARGET_RPM;
        }
    }

    private static void set(int wheel, int param, double value) {
        if (wheel == 0) {
            switch (param) {
                case 0: ShooterConstants.S1_P = value; break;
                case 1: ShooterConstants.S1_I = value; break;
                case 2: ShooterConstants.S1_D = value; break;
                case 3: ShooterConstants.S1_F = value; break;
                default: ShooterConstants.S1_TARGET_RPM = value; break;
            }
        } else {
            switch (param) {
                case 0: ShooterConstants.S2_P = value; break;
                case 1: ShooterConstants.S2_I = value; break;
                case 2: ShooterConstants.S2_D = value; break;
                case 3: ShooterConstants.S2_F = value; break;
                default: ShooterConstants.S2_TARGET_RPM = value; break;
            }
        }
    }

    private void handleButtons() {
        if (gamepad1.y && !prevY) SHOOTER_ON = !SHOOTER_ON;
        if (gamepad1.x && !prevX) selectedWheel = (selectedWheel + 1) % 3;
        if (gamepad1.dpad_up && !prevUp) selectedParam = (selectedParam + PARAMS.length - 1) % PARAMS.length;
        if (gamepad1.dpad_down && !prevDown) selectedParam = (selectedParam + 1) % PARAMS.length;
        if (gamepad1.right_bumper && !prevRb) steps[selectedParam] *= 10.0;
        if (gamepad1.left_bumper && !prevLb) steps[selectedParam] /= 10.0;

        int change = 0;
        if (gamepad1.dpad_right && !prevRight) change = 1;
        if (gamepad1.dpad_left && !prevLeft) change = -1;
        if (change != 0) {
            for (int w = 0; w < 2; w++) {
                if (selectedWheel != 2 && selectedWheel != w) continue;
                double newValue = Math.max(0.0, get(w, selectedParam) + change * steps[selectedParam]);
                set(w, selectedParam, round(newValue));
            }
        }

        prevY = gamepad1.y;
        prevX = gamepad1.x;
        prevUp = gamepad1.dpad_up;
        prevDown = gamepad1.dpad_down;
        prevLeft = gamepad1.dpad_left;
        prevRight = gamepad1.dpad_right;
        prevRb = gamepad1.right_bumper;
        prevLb = gamepad1.left_bumper;
    }

    private boolean pidfChanged(int w) {
        for (int p = 0; p < 4; p++) {
            if (applied[w][p] != get(w, p)) return true;
        }
        return false;
    }

    /** Sends this wheel's P, I, D, F to the hub. */
    private void applyPidf(int w) {
        for (int p = 0; p < 4; p++) applied[w][p] = get(w, p);
        if (motors[w] == null) return;
        motors[w].setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(get(w, 0), get(w, 1), get(w, 2), get(w, 3)));
    }

    private void showTelemetry(double[] rpm) {
        for (int w = 0; w < 2; w++) {
            if (motors[w] == null) continue;
            tele.addData(WHEEL_NAMES[w] + " Target", get(w, 4));
            tele.addData(WHEEL_NAMES[w] + " Velocity", rpm[w]);
        }
        tele.update();
    }

    private double rpmToTicks(double rpm) {
        return ShooterConstants.rpmToTicks(rpm);
    }

    private double ticksToRpm(double ticksPerSecond) {
        return ShooterConstants.ticksToRpm(ticksPerSecond);
    }

    /** Removes floating-point noise like 1.1700000000000002. */
    private static double round(double v) {
        return Math.round(v * 1e6) / 1e6;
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
}

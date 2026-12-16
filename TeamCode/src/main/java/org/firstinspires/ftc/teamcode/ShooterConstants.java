package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

/**
 * All shooter values in one place. BioBuzzTeleOp and the Shooter PIDF Tuner both read
 * from here, so a value tuned in one is used by the other.
 *
 * Change them live in Panels (Configurables -> ShooterConstants) while an OpMode runs.
 * Live changes are lost when the robot app restarts, so copy the final numbers here.
 */
@Configurable
public class ShooterConstants {

    // Encoder ticks per revolution of the motor shaft.
    // 28 = goBILDA Yellow Jacket 1:1 (6000 RPM) or a bare REV HD Hex motor.
    public static double TICKS_PER_REV = 28.0;
    public static double MAX_RPM = 6000.0;

    // Spin direction. Flip one if that wheel turns the wrong way to shoot.
    public static boolean S1_REVERSED = false;
    public static boolean S2_REVERSED = false;

    // Target speeds. Equal = straight shot; different = backspin or topspin.
    public static double S1_TARGET_RPM = 1850;
    public static double S2_TARGET_RPM = 1850;
    public static double RPM_STEP = 150.0;            // dpad left / right in TeleOp
    public static double READY_TOLERANCE_RPM = 75.0;  // "at speed" window for the rumble

    // Hub velocity PIDF, one set per wheel.
    // Starting point: F = 32767 / max ticks per second, P = 0.1*F, I = 0.1*P, D = 0.
    public static double S1_P = 20;
    public static double S1_I = 0.117;
    public static double S1_D = 0.0;
    public static double S1_F = 13.55;

    public static double S2_P = 20;
    public static double S2_I = 0.117;
    public static double S2_D = 0.0;
    public static double S2_F = 13.55;

    // true = dpad up only feeds a ball once both wheels are at speed.
    public static boolean FEED_ONLY_WHEN_READY = false;

    public static DcMotorSimple.Direction s1Direction() {
        return S1_REVERSED ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD;
    }

    public static DcMotorSimple.Direction s2Direction() {
        return S2_REVERSED ? DcMotorSimple.Direction.REVERSE : DcMotorSimple.Direction.FORWARD;
    }

    public static PIDFCoefficients s1Pidf() {
        return new PIDFCoefficients(S1_P, S1_I, S1_D, S1_F);
    }

    public static PIDFCoefficients s2Pidf() {
        return new PIDFCoefficients(S2_P, S2_I, S2_D, S2_F);
    }

    public static double rpmToTicks(double rpm) {
        return rpm * TICKS_PER_REV / 60.0;
    }

    public static double ticksToRpm(double ticksPerSecond) {
        return ticksPerSecond / TICKS_PER_REV * 60.0;
    }

    /** True if the two PIDF sets hold the same numbers. */
    public static boolean samePidf(PIDFCoefficients a, PIDFCoefficients b) {
        return a.p == b.p && a.i == b.i && a.d == b.d && a.f == b.f;
    }
}

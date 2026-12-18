package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.ServoImplEx;

import java.util.Locale;

/**
 * Scoring hardware for AUTO: the two flywheels, intake, transfer and the Axon gate.
 *
 * It shoots the same way as TeleOp's LB: gate open, intake and transfer at BioBuzzTeleOp.SHOOT_FEED_POWER.
 * Flywheel directions and PIDF come from ShooterConstants. Gate positions and feed power come from
 * BioBuzzTeleOp. So a number tuned in TeleOp works here too.
 * A device missing from the robot configuration is skipped (null), and the OpMode still runs.
 */
public class Shooter {

    private final DcMotorEx shooter1, shooter2;
    private final DcMotor intake, transfer;
    private final ServoImplEx gate;
    private double s1Goal = 0.0, s2Goal = 0.0;

    public Shooter(HardwareMap hw) {
        DcMotorEx s1 = getMotorExSafe(hw, "shooter1");
        shooter1 = s1 != null ? s1 : getMotorExSafe(hw, "shooter");
        shooter2 = getMotorExSafe(hw, "shooter2");
        intake = getMotorSafe(hw, "intake");
        transfer = getMotorSafe(hw, "transfer");
        gate = getServoImplExSafe(hw, "axonServo");

        if (shooter1 != null) setupFlywheel(shooter1, ShooterConstants.s1Direction(), ShooterConstants.s1Pidf());
        if (shooter2 != null) setupFlywheel(shooter2, ShooterConstants.s2Direction(), ShooterConstants.s2Pidf());
        for (DcMotor m : new DcMotor[]{intake, transfer}) {
            if (m == null) continue;
            m.setDirection(DcMotorSimple.Direction.FORWARD);
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            m.setPower(0.0);
        }
    }

    /** Spin the flywheels toward these speeds (RPM). Call once; the hub holds the speed. */
    public void spinUp(double s1Rpm, double s2Rpm) {
        s1Goal = s1Rpm;
        s2Goal = s2Rpm;
        if (shooter1 != null) shooter1.setVelocity(ShooterConstants.rpmToTicks(s1Rpm));
        if (shooter2 != null) shooter2.setVelocity(ShooterConstants.rpmToTicks(s2Rpm));
    }

    /** True when every flywheel on the robot is within READY_TOLERANCE_RPM of its goal. */
    public boolean ready() {
        if (shooter1 == null && shooter2 == null) return false;
        if (s1Goal <= 0 && s2Goal <= 0) return false;
        double tol = ShooterConstants.READY_TOLERANCE_RPM;
        return (shooter1 == null || Math.abs(s1Goal - s1Rpm()) <= tol)
                && (shooter2 == null || Math.abs(s2Goal - s2Rpm()) <= tol);
    }

    /** true = gate open and balls fed into the flywheels; false = gate closed, feed stopped. */
    public void feed(boolean on) {
        double power = on ? BioBuzzTeleOp.SHOOT_FEED_POWER : 0.0;
        if (intake != null) intake.setPower(power);
        if (transfer != null) transfer.setPower(power);
        if (gate != null) gate.setPosition(on ? BioBuzzTeleOp.AXON_OPEN : BioBuzzTeleOp.AXON_CLOSED);
    }

    /** Close the gate, stop the feed and let the flywheels coast down. */
    public void stop() {
        feed(false);
        s1Goal = 0.0;
        s2Goal = 0.0;
        if (shooter1 != null) shooter1.setPower(0.0);
        if (shooter2 != null) shooter2.setPower(0.0);
    }

    public double s1Rpm() {
        return shooter1 != null ? ShooterConstants.ticksToRpm(shooter1.getVelocity()) : 0.0;
    }

    public double s2Rpm() {
        return shooter2 != null ? ShooterConstants.ticksToRpm(shooter2.getVelocity()) : 0.0;
    }

    public double s1Goal() {
        return s1Goal;
    }

    public double s2Goal() {
        return s2Goal;
    }

    /** One line for telemetry: which devices were found. */
    public String devices() {
        return String.format(Locale.US, "S1:%s S2:%s Intake:%s Transfer:%s Gate:%s",
                ok(shooter1), ok(shooter2), ok(intake), ok(transfer), ok(gate));
    }

    private static String ok(Object device) {
        return device != null ? "OK" : "MISSING";
    }

    private static void setupFlywheel(DcMotorEx motor, DcMotorSimple.Direction direction, PIDFCoefficients pidf) {
        motor.setDirection(direction);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidf);
        motor.setPower(0.0);
    }

    private static DcMotorEx getMotorExSafe(HardwareMap hw, String name) {
        try {
            return hw.get(DcMotorEx.class, name);
        } catch (Exception e) {
            return null;
        }
    }

    private static DcMotor getMotorSafe(HardwareMap hw, String name) {
        try {
            return hw.get(DcMotor.class, name);
        } catch (Exception e) {
            return null;
        }
    }

    private static ServoImplEx getServoImplExSafe(HardwareMap hw, String name) {
        try {
            return hw.get(ServoImplEx.class, name);
        } catch (Exception e) {
            return null;
        }
    }
}

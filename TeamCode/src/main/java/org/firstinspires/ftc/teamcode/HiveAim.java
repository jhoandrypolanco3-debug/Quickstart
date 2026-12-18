package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

/**
 * Turns the robot to face our HIVE using the Pinpoint pose (no camera).
 * The BIOBUZZ AprilTags move with the HIVE, so the aim comes from odometry instead.
 *
 * Coordinates are Pedro's: inches, origin in the audience / red-wall corner, +x toward blue,
 * +y away from the audience, heading 0 = facing blue, counter-clockwise positive.
 * The HIVE numbers below are for RED. Blue uses the same point turned 180 degrees around the
 * field center (the BIOBUZZ field is rotationally symmetric).
 *
 * Change these live in Panels (Configurables -> HiveAim), then copy the final numbers here.
 */
@Configurable
public class HiveAim {

    // Middle of the RED HIVE, measured from the visualizer's BIOBUZZ field image
    // (https://visualizer.pedropathing.com). The red HIVE is the red half of the center frame.
    // Check against a real field and correct.
    public static double RED_HIVE_X = 57.5;
    public static double RED_HIVE_Y = 70.75;

    // Each HIVE has two CELLS, one each side of RED_HIVE_Y. In the field image the CELL openings are
    // about 26 in apart in y (red: y 58 and 84). 0 = always aim at the middle of the HIVE.
    // LEFT / RIGHT CELL are as our drivers see them from behind our alliance wall. For red, the
    // LEFT CELL is the back-wall one (y 84) and the RIGHT CELL the audience one (y 58).
    public static double CELL_SPACING = 26;

    // The robot aims at the CELL on its own side of the HIVE: above RED_HIVE_Y (red coordinates)
    // the LEFT CELL, below it the RIGHT CELL. The choice only changes once the robot is this many
    // inches past that line, so it doesn't flip back and forth while the robot is beside the HIVE.
    public static double CELL_SWITCH_MARGIN = 3.0;

    // Where the shooter points, relative to the robot's front: 0 = out the front, 180 = out the back.
    public static double SHOOTER_FACING_DEG = 0;

    // Added to the aim heading when the best shot isn't straight at the CELL center.
    // Degrees, positive = aim further left (counter-clockwise). Works the same for red and blue.
    // Each shooting zone can add its own offset on top of this one (ShootingZones).
    public static double AIM_OFFSET_DEG = 0;

    // Turn controller. Power is -1..1, angles in radians.
    public static double TURN_P = 1.2;          // turn power per radian of heading error
    public static double TURN_D = 0.08;         // brakes the turn, per rad/s of turn speed
    public static double TURN_MIN = 0.06;       // smallest power that still turns the robot
    public static double TURN_MAX = 0.8;
    public static double ON_TARGET_DEG = 1.5;   // "aimed" window; TURN_MIN is not added inside it
    public static boolean TURN_REVERSED = false; // set true if the robot turns away from the HIVE

    public static final double FIELD_CENTER = 141.5 / 2;

    /**
     * Which of our HIVE's CELLS to aim at, from the robot's side of the HIVE.
     * @param red our alliance (picked at the start; it never changes during TeleOp)
     * @param lastLeftCell the answer from the last loop, kept while the robot is near the HIVE's middle line
     * @return true = the LEFT CELL, false = the RIGHT CELL
     */
    public static boolean leftCell(Pose robot, boolean red, boolean lastLeftCell) {
        double y = red ? robot.y() : 2 * FIELD_CENTER - robot.y(); // blue: turn into red coordinates
        if (y > RED_HIVE_Y + CELL_SWITCH_MARGIN) return true;
        if (y < RED_HIVE_Y - CELL_SWITCH_MARGIN) return false;
        return lastLeftCell;
    }

    /**
     * The point to aim at, in field coordinates: one CELL of our alliance's HIVE.
     * @param red our alliance; blue's HIVE is the red one turned 180 degrees around the field center
     * @param leftCell true = the LEFT CELL, false = the RIGHT CELL (as our drivers see them)
     */
    public static Pose target(boolean red, boolean leftCell) {
        double x = RED_HIVE_X;
        double y = RED_HIVE_Y + (leftCell ? CELL_SPACING / 2 : -CELL_SPACING / 2);
        if (!red) {
            x = 2 * FIELD_CENTER - x;
            y = 2 * FIELD_CENTER - y;
        }
        return new Pose(x, y);
    }

    /**
     * Robot heading (radians) for the shot: shooter pointed at the target, turned by the offsets.
     * @param zoneOffsetDeg extra offset from the current shooting zone, 0 if none
     */
    public static double headingTo(Pose robot, Pose target, double zoneOffsetDeg) {
        double toTarget = Math.atan2(target.y() - robot.y(), target.x() - robot.x());
        double offsetDeg = AIM_OFFSET_DEG + zoneOffsetDeg - SHOOTER_FACING_DEG;
        return AngleUnit.normalizeRadians(toTarget + Math.toRadians(offsetDeg));
    }

    /** How far to turn, in radians, -PI..PI. Positive = turn counter-clockwise (left). */
    public static double error(Pose robot, Pose target, double zoneOffsetDeg) {
        return AngleUnit.normalizeRadians(headingTo(robot, target, zoneOffsetDeg) - robot.heading());
    }

    public static boolean onTarget(double error) {
        return Math.abs(error) <= Math.toRadians(ON_TARGET_DEG);
    }

    /**
     * Turn power from the heading error. Positive = counter-clockwise (left).
     * @param turnSpeed robot turn speed in rad/s from the Pinpoint, counter-clockwise positive
     */
    public static double turnPower(double error, double turnSpeed) {
        double turn = TURN_P * error - TURN_D * turnSpeed;
        if (!onTarget(error)) turn += Math.signum(error) * TURN_MIN;
        turn = Range.clip(turn, -TURN_MAX, TURN_MAX);
        return TURN_REVERSED ? -turn : turn;
    }
}

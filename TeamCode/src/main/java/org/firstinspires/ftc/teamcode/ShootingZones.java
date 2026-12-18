package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.math.Pose;

/**
 * Shooting zones: rectangles on the field, each with its own flywheel speeds and aim offset.
 * When the robot's center (from the Pinpoint) is inside a zone, TeleOp uses that zone's numbers
 * instead of the ShooterConstants defaults. Outside every zone, the defaults are used.
 *
 * Zones are written for RED (Pedro: inches, origin in the audience / red-wall corner).
 * For blue, the robot's position is turned 180 degrees around the field center before the check,
 * so the same zones work for both alliances. The alliance is picked at the start and never changes,
 * so the zones stay put even when the robot drives into the other half.
 * Read corner coordinates off https://visualizer.pedropathing.com.
 * If two zones overlap, the first one in the list wins.
 *
 * Tuning: drive into a zone, shoot, and change that zone's RPM with dpad left/right (or in Panels:
 * Configurables -> ShootingZones -> ZONES). Live changes are lost on restart, so copy them here.
 *
 * Red HIVE CELL centers for reference: (57.5, 58) audience side and (57.5, 84) back side.
 */
@Configurable
public class ShootingZones {

    public static boolean ENABLED = true;

    // Stay in the current zone until the robot is this far outside it, so the speed doesn't
    // flip back and forth when the robot sits on an edge.
    public static double HYSTERESIS_IN = 2.0;

    // Two zones, one each side of the HIVE (drawn by the team on the Panels field, red alliance view).
    // The robot aims at the CELL on its own side of the HIVE (HiveAim.leftCell), so each zone faces its CELL.
    // LEFT / RIGHT are as our drivers see them from behind our alliance wall, so they mean the same
    // places for red and blue. For red, LEFT SIDE = above the HIVE on Panels (back wall), RIGHT SIDE = below it.
    // Picture: open doc/paths/shooting-zones.pp in the visualizer (keep it in step with these numbers).
    //                    name           minX  maxX   minY   maxY   S1 RPM  S2 RPM  aim offset deg
    public static Zone[] ZONES = {
            new Zone("LEFT SIDE",     34,   111,   98,  141.5,  2000,   1450,   0),  // above the HIVE, faces the LEFT CELL
            new Zone("RIGHT SIDE",    36,   100,    0,    48,   2000,   1450,   0),  // below the HIVE, faces the RIGHT CELL
    };

    public static final double FIELD_CENTER = 141.5 / 2;

    /** One rectangle. Fields are public so Panels can edit them. */
    public static class Zone {
        public String name;
        public boolean enabled = true;
        public double minX, maxX, minY, maxY;
        public double s1Rpm, s2Rpm;
        public double aimOffsetDeg; // added to HiveAim.AIM_OFFSET_DEG; positive = aim further left

        public Zone(String name, double minX, double maxX, double minY, double maxY,
                    double s1Rpm, double s2Rpm, double aimOffsetDeg) {
            this.name = name;
            this.minX = minX;
            this.maxX = maxX;
            this.minY = minY;
            this.maxY = maxY;
            this.s1Rpm = s1Rpm;
            this.s2Rpm = s2Rpm;
            this.aimOffsetDeg = aimOffsetDeg;
        }

        /** true if (x, y) in red coordinates is inside this zone grown by margin inches. */
        public boolean contains(double x, double y, double margin) {
            return x >= minX - margin && x <= maxX + margin && y >= minY - margin && y <= maxY + margin;
        }
    }

    /**
     * The zone the robot is in, or null for none.
     * @param red our alliance: true = red zones, false = blue (the red zones turned 180 degrees)
     * @param current the zone from the last loop (null if none), used for the hysteresis
     */
    public static Zone find(Pose robot, boolean red, Zone current) {
        if (!ENABLED) return null;
        double x = red ? robot.x() : 2 * FIELD_CENTER - robot.x();
        double y = red ? robot.y() : 2 * FIELD_CENTER - robot.y();
        if (current != null && current.enabled && current.contains(x, y, HYSTERESIS_IN)) return current;
        for (Zone z : ZONES) {
            if (z.enabled && z.contains(x, y, 0)) return z;
        }
        return null;
    }
}

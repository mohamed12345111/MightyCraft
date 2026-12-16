package Rendering.Utilities;

public enum Direction {
    LEFT    (-1,  0,  0),
    RIGHT   (+1,  0,  0),
    TOP     ( 0, +1,  0),
    BOTTOM  ( 0, -1,  0),
    FORWARD ( 0,  0, +1),
    BACKWARD( 0,  0, -1);

    public final int dx, dy, dz;
    Direction(int dx, int dy, int dz) { this.dx = dx; this.dy = dy; this.dz = dz; }
}
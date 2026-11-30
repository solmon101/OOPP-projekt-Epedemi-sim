package oopp.project.epedemic_simulation.model;

import java.awt.*;

public class TargetedMovement implements Movement {
    private static final int DEFAULT_SPEED = 5;

    private final int targetX;
    private final int targetY;
    private final int speed;

    TargetedMovement(int x, int y, int speed) {
        this.targetX = x;
        this.targetY = y;
        this.speed = speed;
    }

    TargetedMovement(int x, int y) {
        this(x, y, DEFAULT_SPEED);
    }

    @Override
    public Point nextPosition(int x, int y) {
        int dx = targetX - x;
        int dy = targetY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance <= speed) {
            return new Point(targetX, targetY);
        }
        return new Point(
                x + (int) Math.round(dx / distance * speed), y + (int) Math.round(dy / distance * speed));
    }

    public boolean hasArrived(int x, int y) {
        return (x == targetX && y == targetY);
    }
}

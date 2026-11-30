package oopp.project.epedemic_simulation.model;

import java.awt.Point;
import java.util.Objects;

public class Person {
    private int x;
    private int y;
    private final int homeX;
    private final int homeY;

    private HealthState state;
    private int time;

    private ClosedLocation workplace;
    private Activity activity = Wandering.INSTANCE;

    public Person(int x, int y, HealthState state) {
        this.x = x;
        this.y = y;
        this.homeX = x;
        this.homeY = y;
        this.state = state;
    }

    public Person(int x, int y, HealthState state, int time) {
        this(x, y, state);
        this.time = time;
    }

    public void update(World world) {
        Activity next = activity.update(this, world);
        activity =
                Objects.requireNonNull(
                        next, () -> activity.getClass().getSimpleName() + " returnerade null");
    }

    void move(Movement movement) {
        Point next = movement.nextPosition(x, y);
        x = next.x;
        y = next.y;
    }

    Point getHome() {
        return new Point(homeX, homeY);
    }

    public boolean infect(Infection infection) {
        if (state == HealthState.Susceptible && infection.infect()) {
            changeState(infection);
            return true;
        }
        return false;
    }

    public void changeState(Infection infection) {
        switch (state) {
            case Susceptible:
                state = HealthState.Exposed;
                time = infection.getIncubationPeriod();
                break;
            case Exposed:
                state = HealthState.Infected;
                time = infection.getSickTime();
                break;
            case Infected:
                state = HealthState.Removed;
                break;
            default:
                break;
        }
    }

    public void updateTime() {
        time--;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public HealthState getState() {
        return state;
    }

    public int getTime() {
        return time;
    }

    public ClosedLocation getWorkplace() {
        return workplace;
    }

    void setWorkplace(ClosedLocation workplace) {
        this.workplace = workplace;
    }
}

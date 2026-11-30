package oopp.project.epedemic_simulation.model;

public class Returning implements Activity {
    private final TargetedMovement path;

    private Returning(TargetedMovement path) {
        this.path = path;
    }

    public static Returning from(Person person) {
        return new Returning(
                new TargetedMovement((int) person.getHome().getX(), (int) person.getHome().getY()));
    }

    @Override
    public Activity update(Person person, World world) {
        person.move(path);
        if (path.hasArrived(person.getX(), person.getY())) {
            return Wandering.INSTANCE;
        }
        return this;
    }
}

package oopp.project.epedemic_simulation.model;

public class Staying implements Activity {
    private final CentralLocation location;
    private int ticksLeft;

    public Staying(CentralLocation location, int stayTime) {
        this.location = location;
        this.ticksLeft = stayTime;
    }

    @Override
    public Activity update(Person person, World world) {
        person.move(location.getInteriorMovement());
        ticksLeft--;
        return ticksLeft <= 0 ? Returning.from(person) : this;
    }
}

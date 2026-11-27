package oopp.project.epedemic_simulation.model;

import java.util.Random;

public class Wandering implements Activity{
    public static final Wandering INSTANCE = new Wandering();

    private static final double WORK_CHANCE = 0.01;
    private static final double SHOP_CHANCE = 0.002;

    private Wandering() {}

    @Override
    public Activity update(Person person, World world) {
        person.move(world.getWanderMovement());

        Random random = new Random();
        if(person.getWorkplace() != null && random.nextDouble() < WORK_CHANCE){
            return new Commuting(person.getWorkplace(), random);
        }
        if (random.nextDouble() < SHOP_CHANCE){

        }
        return this;
    }
}

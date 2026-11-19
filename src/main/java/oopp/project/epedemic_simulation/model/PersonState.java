package oopp.project.epedemic_simulation.model;

public class PersonState{
    public String color;
    public enum state {Susceptible, Exposed, Infected, Removed}

    public PersonState(String color){
        this.color = color;
    }

    public static void changeState(Person person){
        switch (person.state){
            case PersonState.state.Susceptible:
                person.state = PersonState.state.Exposed;
                break;
            case PersonState.state.Exposed:
                person.state = PersonState.state.Infected;
                break;
            case PersonState.state.Infected:
                person.state = PersonState.state.Removed;
                break;
        }
    }

}
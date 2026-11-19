package oopp.project.epedemic_simulation.model;

import java.awt.*;
import java.util.HashMap;
import java.util.HashSet;
public class Region {

    public HashMap<Point, HashSet<Person>> coords = new HashMap<>();
    public int width;
    public int height;
    public HashSet<SetEntry> infected = new HashSet<>();
    public HashSet<SetEntry> exposed = new HashSet<>();
    public HashSet<Person> risked = new HashSet<>();
    public int population;
    public int dead = 0;
    public Infection infection;

    public Region(int width, int height, int population, Infection infection){
        this.width = width;
        this.height = height;
        this.population = population;
        this.infection = infection;
    }

    // Kollar alla personer som är tillräckligt nära en smittad person
    // och kör person.infect(inferction) på dem
    // lägger till i exposed om person.infect(person) "lyckades"
    public void checkInfected(){
        for (SetEntry entry: infected){
            for (int i = entry.person.getX()-infection.getRadius(); i <= entry.person.getX()+infection.getRadius(); i++){
                if (i < 0 || i > width){
                    continue;
                }
                for (int j = entry.person.getY()-infection.getRadius(); i <= entry.person.getY()+infection.getRadius(); i++){
                    if (j < 0 || j > height){
                        continue;
                    }
                    Point point = new Point(i, j);
                    for (Person person: coords.get(point)){
                        if (person.getState() != PersonState.state.Susceptible){
                            continue;
                        }
                        if (person.infect(infection)){
                            exposed.add(new SetEntry(person, infection.getIncubationPeriod()));
                        }
                    }
                }
            }
        }
    }

    // Uppdaterar tiden som alla infekterade har kvar tills de blir friska
    // Ändrar deras state om deras sjuktid har tagit slut, tar bort dem från infected
    public void updateInfected(){
        for (SetEntry entry : infected){
            entry.time--;
            if (entry.time <= 0){
                infected.remove(entry);
                entry.person.changeState();
            }
        }
    }

    // Uppdaterar tiden som alla exposed har kvar tills de blir sjuka
    // Ändrar deras state om tiden har tagit slut, flyttar dem till infected
    public void updateExposed(){
        for (SetEntry entry : exposed){
            entry.time--;
            if (entry.time <= 0){
                exposed.remove(entry);
                entry.time = infection.getSickTime();
                infected.add(entry);
                entry.person.changeState();
            }
        }
    }

}

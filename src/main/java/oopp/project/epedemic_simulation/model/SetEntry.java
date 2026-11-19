package oopp.project.epedemic_simulation.model;

public class SetEntry implements Comparable<SetEntry> {
    public Person person;
    public int time;

    public SetEntry(Person person, int time){
        this.person = person;
        this.time = time;
    }

    public void updateTime(){
        this.time--;
    }

    @Override
    public int compareTo(SetEntry entry) {
        return this.time - entry.time;
    }
}

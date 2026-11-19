package oopp.project.epedemic_simulation.model;

public class Infectivity {
    public int infectionRate;

    public Infectivity(int rate){
        this.infectionRate = rate;
    }


    // Någonstans här ska matten in (antagligen setInfectionRate())

    public void setInfectionRate(int rate){
        this.infectionRate = rate;
    }

    public int getInfectionRate(){
        return this.infectionRate;
    }
}

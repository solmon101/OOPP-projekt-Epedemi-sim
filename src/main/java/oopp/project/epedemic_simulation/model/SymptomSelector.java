package oopp.project.epedemic_simulation.model;

public class SymptomSelector {
  private final Infection infection;
  private Symptom active = null;

  public SymptomSelector(Infection infection) {
    this.infection = infection;
  }

  public void select(AllSymptom type) {
    if (active != null) {
      infection.removeSymptom(active);
      active = null;
    }
    active = type.create();
    if (active != null) {
      infection.addSymptom(active);
    }
  }
}

package oopp.project.epedemic_simulation.model.infection;

import java.util.function.Supplier;

public enum AllSymptom {
  NONE("None", null),
  FEVER("Fever", Fever::new),
  COUGH("Cough", Cough::new),
  VOMIT("Vomit", Vomit::new),
  RASH("Rash", Rash::new),
  SNEEZE("Sneeze", Sneeze::new);

  private final String label;
  private final Supplier<Symptom> factory;

  AllSymptom(String lable, Supplier<Symptom> factory) {
    this.label = lable;
    this.factory = factory;
  }

  public String getLabel() {
    return label;
  }

  public Symptom create() {
    return factory == null ? null : factory.get();
  }
}

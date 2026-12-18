package oopp.project.epedemic_simulation.model.infection;

import java.util.function.Supplier;

/**
 * Holds all the available symptoms
 */
public enum AllSymptom {
  NONE("None", null),
  FEVER("Fever", Fever::new),
  COUGH("Cough", Cough::new),
  VOMIT("Vomit", Vomit::new),
  RASH("Rash", Rash::new),
  SNEEZE("Sneeze", Sneeze::new);

  private final String label;
  private final Supplier<Symptom> factory;

  AllSymptom(String label, Supplier<Symptom> factory) {
    this.label = label;
    this.factory = factory;
  }

  /**
   * The label is the name of the symptom
   * @return the name of the symptom
   */
  public String getLabel() {
    return label;
  }

  /**
   * Takes one of the enumerators and returns the corresponding symptom
   * @return the symptom the enumerator stands for
   */
  public Symptom create() {
    return factory == null ? null : factory.get();
  }
}

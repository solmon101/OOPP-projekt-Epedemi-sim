package oopp.project.epedemic_simulation.model.location;

/**
 * An interface to help {@link CentralLocation} determine if people are allowed to enter the
 * location
 */
public interface Guest {
  /**
   * @return the workplace of the person
   */
  ClosedLocation getWorkplace();
}

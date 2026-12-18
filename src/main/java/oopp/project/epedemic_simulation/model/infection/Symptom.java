package oopp.project.epedemic_simulation.model.infection;

/**
 * Contains how each symptom affects an infection
 */
public interface Symptom {

  /**
   * InfectivityMultiplier is how much more contagious a symptom makes an infection
   * @return the infectivity multiplier
   */
  public double getInfectivityMultiplier();

  /**
   * Not fully implemented yet
   * SeverityMultiplier is how much more severy a symptom makes an infection
   * @return the severity multiplier
   */
  public double getSeverityMultiplier();

  /**
   * Not fully implemented yet
   * DeathMultiplier is how much more deadly a symptom makes an infection
   * @return
   */
  public double getDeathMultiplier();

  /**
   * How much the radius increases
   * @return the radius increase
   */
  public int getRadiusIncrease();
}

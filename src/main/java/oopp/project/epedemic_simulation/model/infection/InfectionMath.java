package oopp.project.epedemic_simulation.model.infection;

/**
 * The class that handles all the math for the infection
 */
public final class InfectionMath {
  public static final int TICKS_PER_DAY = 1440;

  /**
   * Creates an object of InfectionMath
   */
  private InfectionMath() {}

  /**
   * Converts the amount of days to the amount of ticks
   * @param days the amount of days to be calculated into ticks
   * @return the amount of ticks in the specified amount of days
   */
  public static int daysToTicks(double days) {
    if (days < 0) throw new IllegalArgumentException("days < 0");
    return (int) Math.round(days * TICKS_PER_DAY);
  }

  /**
   * Converts the amount of ticks to the amount of days
   * @param ticks the amount of ticks to be calculated into days
   * @return the amount of days in the specified amount of ticks
   */
  public static double ticksToDays(int ticks) {
    if (ticks < 0) throw new IllegalArgumentException("ticks < 0");
    return (ticks / (double) TICKS_PER_DAY);
  }

  /**
   * Calculates the probability of a person being infected per day into probality of getting infected every tick
   * @param pDays the probability of a person getting infected per day
   * @return the probability of a person getting infected every tick
   * @throws IllegalArgumentException if the probability goes below 0 or above 1
   */
  public static double dailyToTickProbability(double pDays) {
    if (pDays < 0.0 || pDays > 1.0)
      throw new IllegalArgumentException("pDays must be between 0.0 and 1.0");
    return (1.0 - Math.pow((1.0 - pDays), 1.0 / TICKS_PER_DAY));
  }

  /*Contact number c*/

  /**
   * Gets the amount of expected contact depending on the density and the radius
   * @param density the amount of people per km^2
   * @param radius the radius of which a person can get infected from another person
   * @return the amount f expected contacts
   */
  public static double expectedContacts(double density, double radius) {
    if (density < 0.0 || radius < 0)
      throw new IllegalArgumentException("density < 0 || radius < 0");
    return (density * Math.PI * Math.pow(radius, 2));
  }

  /**
   * @param r0 desired reproduction number
   * @param contacts c, expected number of susceptible individuals within the radius
   * @param sickTicks duration of illness in ticks
   * @return p, probability per contact and tick, 0.0–1.0
   */
  public static double probabilityFromR0(double r0, double contacts, int sickTicks) {
    if (r0 < 0) throw new IllegalArgumentException("r0 < 0");
    if (contacts <= 0 || sickTicks <= 0) {
      throw new IllegalArgumentException("contacts and sickticks must be positive and not zero");
    }
    return Math.min(1.0, r0 / (contacts * sickTicks));
  }

  /**
   * @param p infectiousness; probability per contact between an infected individual and a
   *     susceptible individual, per tick.
   * @param contacts c, the expected number of susceptible individuals within the radius.
   * @param sickTicks duration of illness in ticks.
   * @return r0, the reproduction number (number of new infections per infected individual).
   */
  public static double r0(double p, double contacts, int sickTicks) {
    if (p < 0.0 || p > 1.0) throw new IllegalArgumentException("p < 0.0 || p > 1.0");
    if (contacts <= 0 || sickTicks <= 0)
      throw new IllegalArgumentException("contacts and sickticks must be positive and not zero");
    return contacts * p * sickTicks;
  }
}

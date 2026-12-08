package oopp.project.epedemic_simulation.model;



public final class InfectionMath {
    public static final int TICKS_PER_DAY = 24;

    private InfectionMath() {}

    public static int daysToTicks(double days) {
        if (days < 0) throw new IllegalArgumentException("days < 0");
        return (int) Math.round(days * TICKS_PER_DAY);
    }

    public static double ticksToDays(int ticks) {
        if (ticks < 0) throw new IllegalArgumentException("ticks < 0");
        return (ticks / (double) TICKS_PER_DAY);
    }

    public static double dailyToTickProbability(double pDays) {
        if (pDays < 0.0 || pDays > 1.0)
            throw new IllegalArgumentException("pDays must be between 0.0 and 1.0");
        return (1.0 - Math.pow((1.0 - pDays), 1.0 / TICKS_PER_DAY));
    }

    /*Kontakttalet c*/
    public static double expectedContacts(double density, double radius) {
        if (density < 0.0 || radius < 0)  throw new IllegalArgumentException("density < 0 || radius < 0");
        return (density * Math.PI * Math.pow(radius, 2));
    }

    /**
     * @param r0         önskat reproduktionstal
     * @param contacts   c, förväntat antal mottagliga inom radien
     * @param sickTicks  sjuktid i ticks
     * @return p, sannolikhet per kontakt och tick, 0.0-1.0
     */
    public static double probabilityFromR0(double r0, double contacts, int sickTicks) {
        if (r0 < 0) throw new IllegalArgumentException("r0 < 0");
        if (contacts <= 0 || sickTicks <= 0) {
            throw new IllegalArgumentException("contacts and sickticks must be positive and not zero");
        }
        return Math.min(1.0, r0 / (contacts * sickTicks));
    }

    /**
     * @param p  smittsamheten. Sannolikhet per smittad-mottaglig kontakt per tick.
     * @param contacts   c, förväntat antal mottagliga inom radien
     * @param sickTicks  sjuktid i ticks
     * @return r0 reproduktionstalet, smittade per smittad
     */
    public static double r0(double p, double contacts, int sickTicks) {
        if (p < 0.0 || p > 1.0) throw new IllegalArgumentException("p < 0.0 || p > 1.0");
        if (contacts <= 0 || sickTicks <= 0)
            throw new IllegalArgumentException("contacts and sickticks must be positive and not zero");
        return contacts * p * sickTicks;
    }
}



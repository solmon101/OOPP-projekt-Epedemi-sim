package oopp.project.epedemic_simulation.map;

import java.util.List;

/**
 * A district's name and boundary, as read from the map
 *
 * @param name name of area
 * @param rings list of lists of coordinates (lon,lat)
 */
public record NamedBoundary(String name, List<List<double[]>> rings) {}

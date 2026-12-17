package oopp.project.epedemic_simulation.map;

import java.util.List;

/**
 * rocord of a boundary with rings as list of coordinates and name of area
 *
 * @param name name of area
 * @param rings list of lists of coordinates (lat, lon)
 */
public record NamedBoundary(String name, List<List<double[]>> rings) {}

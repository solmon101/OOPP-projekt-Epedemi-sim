package oopp.project.epedemic_simulation.map;

import java.util.List;

public record NamedBoundary(String name, List<List<double[]>> rings) {}

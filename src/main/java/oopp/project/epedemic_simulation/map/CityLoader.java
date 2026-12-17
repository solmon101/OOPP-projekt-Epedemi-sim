package oopp.project.epedemic_simulation.map;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.model.geometry.PolygonArea;
import oopp.project.epedemic_simulation.model.region.CompositeRegion;
import oopp.project.epedemic_simulation.model.region.District;
import oopp.project.epedemic_simulation.model.region.Region;

/**
 * Loads a city and its districts from OpenStreetMap and builds a {@link CompositeRegion} of them.
 */
public class CityLoader {
  private final NominatimClient nominatimClient;
  private final OverPassClient overPassClient;
  private final GeoJsonParser parser = new GeoJsonParser();

  /**
   * Creates a loader that caches map data in the given directory
   *
   * @param cacheDir Directory for the cache map
   */
  public CityLoader(Path cacheDir) {
    this.nominatimClient = new NominatimClient(cacheDir);
    this.overPassClient = new OverPassClient(cacheDir);
  }

  /**
   * Loads a city and returns it as a region made of its districts}
   *
   * @param city the city to fetch data from, must be a swedish city
   * @param adminLevel the OpenStreetMap {@code admin_level} of the districts, 10 gives the primary
   *     areas of Swedish cities
   * @return returns a {@link CompositeRegion} with all the subareas found, if none are found it
   *     uses the whole city
   * @throws IOException if connection with API is not found or lost
   * @throws InterruptedException if the operation is interrupted
   * @throws IllegalArgumentException if no city with that name is found
   */
  public CompositeRegion load(String city, int adminLevel)
      throws IOException, InterruptedException {
    String cityGeoJson = nominatimClient.FetchBoundary(city);
    long cityId = parser.relationID(cityGeoJson);
    List<OsmArea> subareas;
    try {
      subareas = overPassClient.findSubareas(cityId, adminLevel);
    } catch (IOException e) {
      // Overpass is often overloaded (502/504), the city still works as one district
      System.err.println("Overpass unavailable (" + e.getMessage() + "), using the whole city");
      subareas = List.of();
    }
    if (subareas.isEmpty()) {
      // No districts at this level: use the whole city as one district
      NamedBoundary whole = new NamedBoundary(city, parser.firstBoundary(cityGeoJson));
      return buildRegion(city, List.of(whole));
    }

    List<Long> ids = subareas.stream().map(OsmArea::id).toList();
    List<NamedBoundary> boundaries = new ArrayList<>();
    for (String json : nominatimClient.lookup(ids)) {
      boundaries.addAll(parser.allBoundaries(json));
    }
    return buildRegion(city, boundaries);
  }

  /**
   * Helper for {@link #load(String, int)}, builds {@link PolygonArea} for each subarea
   *
   * @param name name of the whole region e.g. the city
   * @param boundaries all the subareas as a list of {@link
   *     oopp.project.epedemic_simulation.map.NamedBoundary}
   * @return {@link oopp.project.epedemic_simulation.model.region.CompositeRegion} with all subareas
   */
  private CompositeRegion buildRegion(String name, List<NamedBoundary> boundaries) {
    List<List<double[]>> allRings = new ArrayList<>();
    for (NamedBoundary b : boundaries) {
      allRings.addAll(b.rings());
    }
    // One projection for all districts, so they keep their positions relative to each other
    MapProjection projection = new MapProjection(allRings);

    List<Region> districts = new ArrayList<>();
    for (NamedBoundary b : boundaries) {
      PolygonArea border = new PolygonArea(projection.toWorld(b.rings()));
      districts.add(new District(b.name(), border));
    }

    return new CompositeRegion(name, districts);
  }
}

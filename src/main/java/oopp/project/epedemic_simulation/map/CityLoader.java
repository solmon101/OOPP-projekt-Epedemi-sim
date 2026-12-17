package oopp.project.epedemic_simulation.map;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.model.geometry.PolygonArea;
import oopp.project.epedemic_simulation.model.region.CompositeRegion;
import oopp.project.epedemic_simulation.model.region.District;
import oopp.project.epedemic_simulation.model.region.Region;

/** Manages the loading of teh city with subareas */
public class CityLoader {
  private final NominatimClient nominatimClient;
  private final OverPassClient overPassClient;
  private final GeoJsonParser parser = new GeoJsonParser();

  /**
   * @param cacheDir Directory for the cache map
   */
  public CityLoader(Path cacheDir) {
    this.nominatimClient = new NominatimClient(cacheDir);
    this.overPassClient = new OverPassClient();
  }

  /**
   * Load and create a compositeRegion from a city name and admin-level {@link
   * oopp.project.epedemic_simulation.model.region.CompositeRegion}
   *
   * @param city the city to fetch data from, must be a swedish city
   * @param adminLevel the level to look at, different for different countries eg. swedish cities
   *     level 10 - suburbs
   * @return returns a {@link oopp.project.epedemic_simulation.model.region.CompositeRegion} with
   *     all the subareas found
   * @throws IOException if connection with API is not found or lost
   * @throws InterruptedException if the operation is interrupted
   */
  public CompositeRegion load(String city, int adminLevel)
      throws IOException, InterruptedException {
    String cityGeoJson = nominatimClient.FetchBoundary(city);
    long cityId = parser.relationID(cityGeoJson);
    List<OsmArea> subareas = overPassClient.findSubareas(cityId, adminLevel);
    if (subareas.isEmpty()) {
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
   * Helper for Cityloader.load, builds {@link
   * oopp.project.epedemic_simulation.model.geometry.PolygonArea} for each subarea
   *
   * @param name name of the subarea
   * @param boundaries all the subareas as a list of {@link
   *     oopp.project.epedemic_simulation.map.NamedBoundary}
   * @return {@link oopp.project.epedemic_simulation.model.region.CompositeRegion} with all subareas
   */
  private CompositeRegion buildRegion(String name, List<NamedBoundary> boundaries) {
    List<List<double[]>> allRings = new ArrayList<>();
    for (NamedBoundary b : boundaries) {
      allRings.addAll(b.rings());
    }
    MapProjection projection = new MapProjection(allRings);

    List<Region> districts = new ArrayList<>();
    for (NamedBoundary b : boundaries) {
      PolygonArea border = new PolygonArea(projection.toWorld(b.rings()));
      districts.add(new District(b.name(), border));
    }

    return new CompositeRegion(name, districts);
  }
}

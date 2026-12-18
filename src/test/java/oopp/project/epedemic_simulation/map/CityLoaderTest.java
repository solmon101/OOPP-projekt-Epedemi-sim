package oopp.project.epedemic_simulation.map;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.model.region.CompositeRegion;
import oopp.project.epedemic_simulation.model.region.District;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Loads a made-up city from cached answers, so the whole chain (search, Overpass, lookup, parsing,
 * projection) is tested without network.
 */
class CityLoaderTest {

  private static final long CITY_ID = 1000;

  @TempDir Path cacheDir;

  /** A rectangle as a GeoJSON polygon, (lon, lat) in degrees. */
  private static String rectangle(double lon0, double lat0, double lon1, double lat1) {
    return "{\"type\":\"Polygon\",\"coordinates\":[[[%s,%s],[%s,%s],[%s,%s],[%s,%s],[%s,%s]]]}"
        .formatted(lon0, lat0, lon1, lat0, lon1, lat1, lon0, lat1, lon0, lat0);
  }

  private static String feature(String properties, String geometry) {
    return "{\"type\":\"Feature\",\"properties\":" + properties + ",\"geometry\":" + geometry + "}";
  }

  private void write(String file, String content) throws IOException {
    Files.writeString(cacheDir.resolve(file), content);
  }

  /** The city: 0.02° × 0.01° around (12.0, 57.0), about 1.2 km × 1.1 km. */
  private void cacheCitySearch() throws IOException {
    write(
        "Testby.geojson",
        "{\"type\":\"FeatureCollection\",\"features\":["
            + feature(
                "{\"osm_type\":\"relation\",\"osm_id\":" + CITY_ID + ",\"name\":\"Testby\"}",
                rectangle(12.00, 57.00, 12.02, 57.01))
            + "]}");
  }

  private void cacheOverpass(String json) throws IOException {
    write("overpass_" + CITY_ID + "_adminLevel_10.json", json);
  }

  private static List<String> districtNames(CompositeRegion city) {
    List<String> names = new ArrayList<>();
    city.forEachDistrict(d -> names.add(d.getName()));
    return names;
  }

  @Test
  void loadsTheDistrictsOfACity() throws Exception {
    cacheCitySearch();
    cacheOverpass(
        "{\"elements\":[{\"id\":1,\"tags\":{\"name\":\"West\"}},{\"id\":2,\"tags\":{\"name\":\"East\"}}]}");
    write(
        "lookup_1_2.geojson",
        "{\"type\":\"FeatureCollection\",\"features\":["
            + feature("{\"osm_id\":1,\"name\":\"West\"}", rectangle(12.00, 57.00, 12.01, 57.01))
            + ","
            + feature("{\"osm_id\":2,\"name\":\"East\"}", rectangle(12.01, 57.00, 12.02, 57.01))
            + "]}");

    CompositeRegion city = new CityLoader(cacheDir).load("Testby", 10);

    assertEquals("Testby", city.getName());
    assertEquals(List.of("West", "East"), districtNames(city));
  }

  @Test
  void districtsKeepTheirPlacesOnTheMap() throws Exception {
    loadsTheDistrictsOfACity(); // same cache
    CompositeRegion city = new CityLoader(cacheDir).load("Testby", 10);

    // The west half of the city belongs to West and the east half to East
    int width = city.getBoundingBox().getWidth();
    int middleY = city.getBoundingBox().getHeight() / 2;
    District west = city.findDistrictAt(width / 4, middleY);
    District east = city.findDistrictAt(3 * width / 4, middleY);
    assertNotNull(west);
    assertNotNull(east);
    assertEquals("West", west.getName());
    assertEquals("East", east.getName());
  }

  @Test
  void sizeOfTheCityIsRealistic() throws Exception {
    cacheCitySearch();
    cacheOverpass("{\"elements\":[]}");
    CompositeRegion city = new CityLoader(cacheDir).load("Testby", 10);
    // 0.02° of longitude at 57° ≈ 1.21 km, 0.01° of latitude ≈ 1.11 km; 1 km = 10 000 dm
    assertEquals(12_100, city.getBoundingBox().getWidth(), 200);
    assertEquals(11_100, city.getBoundingBox().getHeight(), 200);
  }

  @Test
  void usesTheWholeCityWhenThereAreNoDistricts() throws Exception {
    cacheCitySearch();
    cacheOverpass("{\"elements\":[]}");
    CompositeRegion city = new CityLoader(cacheDir).load("Testby", 10);
    assertEquals(List.of("Testby"), districtNames(city));
  }

  @Test
  void usesTheWholeCityWhenOverpassFails() throws Exception {
    cacheCitySearch();
    cacheOverpass("{\"remark\":\"runtime error: Query timed out\",\"elements\":[]}");
    CompositeRegion city = new CityLoader(cacheDir).load("Testby", 10);
    assertEquals(List.of("Testby"), districtNames(city));
  }

  @Test
  void unknownCityIsAnError() throws Exception {
    write("Nowhere.geojson", "{\"type\":\"FeatureCollection\",\"features\":[]}");
    assertThrows(
        IllegalArgumentException.class, () -> new CityLoader(cacheDir).load("Nowhere", 10));
  }
}

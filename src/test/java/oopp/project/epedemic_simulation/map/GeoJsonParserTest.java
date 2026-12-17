package oopp.project.epedemic_simulation.map;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class GeoJsonParserTest {

  private final GeoJsonParser parser = new GeoJsonParser();

  private static final String SQUARE =
      "[[12.0,57.0],[12.1,57.0],[12.1,57.1],[12.0,57.1],[12.0,57.0]]";
  private static final String HOLE =
      "[[12.04,57.04],[12.06,57.04],[12.06,57.06],[12.04,57.06],[12.04,57.04]]";

  private static String feature(String properties, String geometry) {
    return "{\"type\":\"Feature\",\"properties\":" + properties + ",\"geometry\":" + geometry + "}";
  }

  private static String collection(String... features) {
    return "{\"type\":\"FeatureCollection\",\"features\":[" + String.join(",", features) + "]}";
  }

  private static final String POINT = "{\"type\":\"Point\",\"coordinates\":[12.05,57.05]}";
  private static final String POLYGON_WITH_HOLE =
      "{\"type\":\"Polygon\",\"coordinates\":[" + SQUARE + "," + HOLE + "]}";
  private static final String MULTI_POLYGON =
      "{\"type\":\"MultiPolygon\",\"coordinates\":[[" + SQUARE + "],[" + HOLE + "]]}";

  private static final String CITY =
      "{\"osm_type\":\"relation\",\"osm_id\":935611,\"name\":\"Testby\"}";

  @Test
  void readsAllRingsOfAPolygonIncludingHoles() {
    List<List<double[]>> rings = parser.firstBoundary(collection(feature(CITY, POLYGON_WITH_HOLE)));
    assertEquals(2, rings.size(), "outer ring + hole");
    assertEquals(5, rings.get(0).size());
  }

  @Test
  void keepsTheLonLatOrder() {
    double[] first =
        parser.firstBoundary(collection(feature(CITY, POLYGON_WITH_HOLE))).get(0).get(0);
    assertEquals(12.0, first[0], 0, "index 0 should be longitude");
    assertEquals(57.0, first[1], 0, "index 1 should be latitude");
  }

  @Test
  void readsEveryPartOfAMultiPolygon() {
    List<List<double[]>> rings = parser.firstBoundary(collection(feature(CITY, MULTI_POLYGON)));
    assertEquals(2, rings.size());
  }

  @Test
  void skipsFeaturesWithoutAPolygon() {
    String json =
        collection(
            feature("{\"osm_type\":\"node\",\"osm_id\":1}", POINT),
            feature(CITY, POLYGON_WITH_HOLE));
    assertEquals(2, parser.firstBoundary(json).size());
    assertEquals(935611, parser.relationId(json), "the id should come from the polygon feature");
  }

  @Test
  void throwsWhenThereIsNoPolygon() {
    String json = collection(feature("{\"osm_type\":\"node\",\"osm_id\":1}", POINT));
    assertThrows(IllegalArgumentException.class, () -> parser.firstBoundary(json));
  }

  @Test
  void throwsWhenTheBoundaryIsNotARelation() {
    String json = collection(feature("{\"osm_type\":\"way\",\"osm_id\":42}", POLYGON_WITH_HOLE));
    assertThrows(IllegalArgumentException.class, () -> parser.relationId(json));
  }

  @Test
  void allBoundariesReadsEveryNamedDistrict() {
    String json =
        collection(
            feature("{\"osm_id\":1,\"name\":\"Askim\"}", POLYGON_WITH_HOLE),
            feature("{\"osm_id\":2,\"name\":\"Billdal\"}", MULTI_POLYGON));
    List<NamedBoundary> boundaries = parser.allBoundaries(json);
    assertEquals(2, boundaries.size());
    assertEquals("Askim", boundaries.get(0).name());
    assertEquals("Billdal", boundaries.get(1).name());
    assertEquals(2, boundaries.get(1).rings().size());
  }

  @Test
  void allBoundariesNamesAreasWithoutAName() {
    String json = collection(feature("{\"osm_id\":77}", POLYGON_WITH_HOLE));
    assertEquals("Area 77", parser.allBoundaries(json).get(0).name());
  }

  @Test
  void allBoundariesSkipsFeaturesWithoutAPolygon() {
    String json =
        collection(
            feature("{\"osm_id\":1,\"name\":\"Point\"}", POINT),
            feature("{\"osm_id\":2,\"name\":\"Area\"}", POLYGON_WITH_HOLE));
    List<NamedBoundary> boundaries = parser.allBoundaries(json);
    assertEquals(1, boundaries.size());
    assertEquals("Area", boundaries.get(0).name());
  }

  @Test
  void allBoundariesOfEmptyCollectionIsEmpty() {
    assertTrue(parser.allBoundaries(collection()).isEmpty());
  }
}

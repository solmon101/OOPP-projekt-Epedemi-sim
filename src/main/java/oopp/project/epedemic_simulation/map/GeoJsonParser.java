package oopp.project.epedemic_simulation.map;

import com.google.gson.*;
import java.util.ArrayList;
import java.util.List;

/** Reads boundaries and ids from Nominatim's GeoJSON answers */
public class GeoJsonParser {

  /**
   * Gets the first boundary of geoJson data and returns a list of rings of (lon, lat) pairs in
   * degrees
   *
   * @param geoJson the geoJson data
   * @return the rings of the boundary, holes and separate parts are included as rings
   * @throws IllegalArgumentException if the data contains no polygon
   */
  public List<List<double[]>> firstBoundary(String geoJson) {
    JsonObject object = firstPolygon(geoJson).get("geometry").getAsJsonObject();
    return readGeometry(object);
  }

  /**
   * Gets the openstreetmap relationId from geoJson data
   *
   * @param geoJson the data
   * @return the relationId
   */
  public long relationId(String geoJson) {
    JsonObject object = firstPolygon(geoJson).get("properties").getAsJsonObject();
    if (!object.get("osm_type").getAsString().equals("relation")) {
      throw new IllegalArgumentException("No relationId found");
    }
    return object.get("osm_id").getAsLong();
  }

  /**
   * Fetches all the boundaries from geoJson data and returns a list of {@link NamedBoundary} which
   * contains the name of the area and the boundary coordinates as lists of coordinates
   *
   * @param geoJson the data
   * @return the list of {@link NamedBoundary}
   */
  public List<NamedBoundary> allBoundaries(String geoJson) {
    List<NamedBoundary> boundaries = new ArrayList<>();
    JsonObject root = JsonParser.parseString(geoJson).getAsJsonObject();
    for (JsonElement feature : root.get("features").getAsJsonArray()) {
      JsonObject object = feature.getAsJsonObject();
      JsonObject element = object.get("geometry").getAsJsonObject();
      if (element.get("type").getAsString().equals("Polygon")
          || element.get("type").getAsString().equals("MultiPolygon")) {
        JsonObject properties = object.get("properties").getAsJsonObject();
        if (properties.has("name")) {
          boundaries.add(
              new NamedBoundary(properties.get("name").getAsString(), readGeometry(element)));
        } else {
          boundaries.add(
              new NamedBoundary(
                  "Area " + properties.get("osm_id").getAsString(), readGeometry(element)));
        }
      }
    }
    return boundaries;
  }

  /**
   * Helper method to fetch the first {@link com.google.gson.JsonObject} that is a polygon
   *
   * @param geoJson the geoJson data to fetch from
   * @return the json object
   */
  private JsonObject firstPolygon(String geoJson) {
    JsonObject root = JsonParser.parseString(geoJson).getAsJsonObject();
    JsonArray features = root.get("features").getAsJsonArray();
    for (JsonElement feature : features) {
      JsonObject object = feature.getAsJsonObject();
      String type = object.get("geometry").getAsJsonObject().get("type").getAsString();
      if (type.equals("Polygon") || type.equals("MultiPolygon")) {
        return object;
      }
    }
    throw new IllegalArgumentException("No polygons found");
  }

  /**
   * Helper method to read the geometry of a {@link com.google.gson.JsonObject} and returns the
   * lists of coordinates
   *
   * @param geometry The {@link com.google.gson.JsonObject} to read the geometry of
   * @return the lists of coordinates
   */
  private List<List<double[]>> readGeometry(JsonObject geometry) {
    List<List<double[]>> coordsList = new ArrayList<>();
    String type = geometry.get("type").getAsString();
    if (type.equals("Polygon")) {
      for (JsonElement ring : geometry.get("coordinates").getAsJsonArray()) {
        coordsList.add(readPolygon(ring.getAsJsonArray()));
      }
      return coordsList;
    }
    if (type.equals("MultiPolygon")) {
      JsonArray polygons = geometry.get("coordinates").getAsJsonArray();
      for (JsonElement polygon : polygons) {
        for (JsonElement ring : polygon.getAsJsonArray()) {
          coordsList.add(readPolygon(ring.getAsJsonArray()));
        }
      }
      return coordsList;
    }
    throw new IllegalArgumentException("Unexpected geometry: " + type);
  }

  /**
   * Helper method to read one ring as a list of {@code (lon,lat)} pairs
   *
   * @param polygon the polygon to read the coordinates from
   * @return the list of coordinates
   */
  private List<double[]> readPolygon(JsonArray polygon) {
    List<double[]> coordinates = new ArrayList<>();
    for (JsonElement pair : polygon.getAsJsonArray()) {
      double[] coord = {
        pair.getAsJsonArray().get(0).getAsDouble(), pair.getAsJsonArray().get(1).getAsDouble()
      };
      coordinates.add(coord);
    }

    return coordinates;
  }
}

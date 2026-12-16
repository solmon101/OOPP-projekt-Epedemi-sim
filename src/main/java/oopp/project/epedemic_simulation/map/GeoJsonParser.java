package oopp.project.epedemic_simulation.map;

import com.google.gson.*;
import java.util.ArrayList;
import java.util.List;

public class GeoJsonParser {
  public List<List<double[]>> firstBoundary(String geoJson) {
    JsonObject object = firstPolygon(geoJson).get("geometry").getAsJsonObject();
    return readGeometry(object);
  }

  public long relationID(String geoJson) {
    JsonObject object = firstPolygon(geoJson);
    return object.get("properties").getAsJsonObject().get("osm_id").getAsLong();
  }

  public List<NamedBoundary> allBoundaries(String geoJson) {
    List<NamedBoundary> boundaries = new ArrayList<>();
    JsonObject root = JsonParser.parseString(geoJson).getAsJsonObject();
    for (JsonElement feature : root.get("features").getAsJsonArray()) {
      JsonObject object = feature.getAsJsonObject();
      JsonObject element = object.get("geometry").getAsJsonObject();
      if (element.get("type").getAsString().equals("Polygon")
          || element.get("type").getAsString().equals("MultiPolygon")) {
        boundaries.add(
            new NamedBoundary(
                object.get("properties").getAsJsonObject().get("name").getAsString(),
                readGeometry(element)));
      }
    }
    return boundaries;
  }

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

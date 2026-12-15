package oopp.project.epedemic_simulation.map;

import com.google.gson.*;
import java.util.ArrayList;
import java.util.List;

public class GeoJsonParser {
  public List<List<double[]>> firstBoundary(String geoJson) {
    List<List<double[]>> coordsList = new ArrayList<>();
    JsonObject object = firstPolygon(geoJson).get("geometry").getAsJsonObject();
    String type = object.get("type").getAsString();
    if (type.equals("Polygon")) {
      for (JsonElement ring : object.get("coordinates").getAsJsonArray()) {
        coordsList.add(readPolygon(ring.getAsJsonArray()));
      }
      return coordsList;
    }
    if (type.equals("MultiPolygon")) {
      JsonArray polygons = object.get("coordinates").getAsJsonArray();
      for (JsonElement polygon : polygons) {
        for (JsonElement ring : polygon.getAsJsonArray()) {
          coordsList.add(readPolygon(ring.getAsJsonArray()));
        }
      }
      return coordsList;
    }
    throw new IllegalArgumentException("Unexpected geometry type: " + type);
  }

  public long relationID(String geoJson) {
    JsonObject object = firstPolygon(geoJson);
    return object.get("properties").getAsJsonObject().get("osm_id").getAsLong();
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

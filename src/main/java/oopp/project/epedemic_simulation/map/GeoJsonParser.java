package oopp.project.epedemic_simulation.map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;

public class GeoJsonParser {
  public List<List<double[]>> firstBoundary(String geoJson) throws IllegalArgumentException {
    List<List<double[]>> coordsList = new ArrayList<>();
    JsonObject root = JsonParser.parseString(geoJson).getAsJsonObject();
    JsonArray features = root.get("features").getAsJsonArray();
    for (JsonElement feature : features) {
      JsonObject object = feature.getAsJsonObject().get("geometry").getAsJsonObject();
      String type = object.get("type").getAsString();
      if (type.equals("Polygon")) {
        coordsList.add(
            readPolygon(object.get("coordinates").getAsJsonArray().get(0).getAsJsonArray()));
      }
      if (type.equals("MultiPolygon")) {
        JsonArray polygons = object.get("coordinates").getAsJsonArray().get(0).getAsJsonArray();
        for (JsonElement polygon : polygons) {
          coordsList.add(readPolygon(polygon.getAsJsonArray()));
        }
      }
    }
    if (coordsList.isEmpty()) {
      throw new IllegalArgumentException("No polygons found");
    }
    return coordsList;
  }

  private List<double[]> readPolygon(JsonArray polygon) {
    List<double[]> coordinates = new ArrayList<>();
    for (JsonElement pair : polygon) {
      double[] coord = {
        pair.getAsJsonArray().get(0).getAsDouble(), pair.getAsJsonArray().get(1).getAsDouble()
      };
      coordinates.add(coord);
    }

    return coordinates;
  }
}

package oopp.project.epedemic_simulation.map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Class for fetching and parse overpass data The data is structured as JSOn and is fetched by
 * API-calls
 */
public class OverPassClient {
  private final HttpClient client = HttpClient.newHttpClient();
  private static final String OVERPASS_URL = "https://overpass-api.de/api/interpreter";
  private static final String USER_AGENT = "EpidemicSimulator/1.0 (Chalmers student project)";
  private final Path cacheDir;

  public OverPassClient(Path cacheDir) {
    this.cacheDir = cacheDir;
  }

  /**
   * Fetches data from the API
   *
   * @param cityRelationId the openstreetmap realationId
   * @param adminLevel what adminlevel to use depending on hte city and the level you want to get
   *     the subareas
   * @return List of {@link oopp.project.epedemic_simulation.map.OsmArea} with their osm relationIds
   *     and name
   * @throws IOException if connection with API is lost or not found
   * @throws InterruptedException if an operation is interrupted
   */
  public List<OsmArea> findSubareas(long cityRelationId, int adminLevel)
      throws IOException, InterruptedException {
    Path cacheFile =
        cacheDir.resolve("overpass_" + cityRelationId + "_" + "adminLevel_" + adminLevel + ".json");
    if (Files.exists(cacheFile)) {
      return parseAreas(Files.readString(cacheFile));
    }
    String query =
        """
                [out:json][timeout:60];
                area(%d)->.city;
                rel(area.city)[boundary=administrative][admin_level=%d];
                out tags;
                """
            .formatted(3_600_000_000L + cityRelationId, adminLevel);

    HttpRequest request =
        HttpRequest.newBuilder(URI.create(OVERPASS_URL))
            .header("User-Agent", USER_AGENT)
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(
                HttpRequest.BodyPublishers.ofString(
                    "data=" + URLEncoder.encode(query, StandardCharsets.UTF_8)))
            .build();
    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 200) {
      throw new IOException("Overpass answered with status code: " + response.statusCode());
    }
    List<OsmArea> areas = parseAreas(response.body());
    if (!areas.isEmpty()) {
      Files.createDirectories(cacheFile.getParent());
      Files.writeString(cacheFile, response.body());
    }

    return areas;
  }

  /**
   * Parse the json object into list of {@link oopp.project.epedemic_simulation.map.OsmArea}
   *
   * @param geoJson the json data from findSubareas
   * @return list of {@link oopp.project.epedemic_simulation.map.OsmArea} that contains all the osm
   *     relationIDs and names of subareasa
   */
  private List<OsmArea> parseAreas(String geoJson) {
    List<OsmArea> areas = new ArrayList<>();
    JsonObject root = JsonParser.parseString(geoJson).getAsJsonObject();
    JsonArray elements = root.get("elements").getAsJsonArray();
    for (JsonElement element : elements) {
      if (element.getAsJsonObject().has("tags")) {
        JsonObject tags = element.getAsJsonObject().get("tags").getAsJsonObject();
        if (!tags.has("name")) {
          continue;
        }
        areas.add(
            new OsmArea(
                element.getAsJsonObject().get("id").getAsLong(), tags.get("name").getAsString()));
      }
    }
    return areas;
  }
}

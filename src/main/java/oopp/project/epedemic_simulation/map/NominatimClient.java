package oopp.project.epedemic_simulation.map;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Fetches boundaries from Nominatim’s search and lookup APIs and caches every answer on disk.
 * Follows Nominatim’s usage policy of at most one request per second
 */
public class NominatimClient {
  private static final String BASE_URL = "https://nominatim.openstreetmap.org/search";
  private static final String USER_AGENT =
      "EpidemicSimulator/1.0 (Chalmers Chalmers TDA367; simud@student.chalmers.se)";
  private static final HttpClient client = HttpClient.newHttpClient();
  private static final String LOOKUP_URL =
      "https://nominatim.openstreetmap.org/lookup"
          + "?osm_ids=%s&format=geojson&polygon_geojson=1&polygon_threshold=0.0001";

  private final Path cacheDir;

  /**
   * Creates a client that stores answers in the given directory
   *
   * @param cachePath the path of the cache directory
   */
  public NominatimClient(Path cachePath) {
    this.cacheDir = cachePath;
  }

  /**
   * Fetch boundary data for a single area such as a city, the search is limited to Sweden {@code
   * countrycodes=se}. Answers are cached to help speed and skip API calls
   *
   * @param city name of the city to fetch data for
   * @return a string with geojsondata
   * @throws IOException if connection with API is lost or not found
   * @throws InterruptedException if an operation is interrupted
   */
  public String FetchBoundary(String city) throws IOException, InterruptedException {
    Path fileDir = cacheDir.resolve(fileNameFor(city));
    String url =
        BASE_URL
            + "?q="
            + URLEncoder.encode(city, StandardCharsets.UTF_8)
            + "&format=geojson&polygon_geojson=1&limit=5&polygon_threshold=0.0005&countrycodes=se";
    return getCached(url, fileDir);
  }

  /**
   * Fetches boundaries in batches of 50 ids, returns one GeoJSON string per batch
   *
   * @param relationIds list of openstreetmap relationId to fetch data for
   * @return List of {@link String} that contains all areas goejson data
   * @throws IOException if connection to API is lost or not found
   * @throws InterruptedException if an operation is interrupted
   */
  public List<String> lookup(List<Long> relationIds) throws IOException, InterruptedException {
    List<String> responses = new ArrayList<>();

    for (int i = 0; i < relationIds.size(); i += 50) {
      List<Long> batch = relationIds.subList(i, Math.min(i + 50, relationIds.size()));
      String osmIds = batch.stream().map(id -> "R" + id).collect(Collectors.joining(","));
      Path cacheFile =
          cacheDir.resolve(
              "lookup_"
                  + batch.getFirst().toString()
                  + "_"
                  + batch.getLast().toString()
                  + ".geojson");
      String url = LOOKUP_URL.formatted(osmIds);
      responses.add(getCached(url, cacheFile));
    }
    return responses;
  }

  /**
   * Fetches data from cached file if it exists or from the Nominatim API
   *
   * @param url url for the API call
   * @param cacheFile cachefile path to look for file or save file to
   * @return the json data from the results either cached or API calls
   * @throws IOException if connection to the API is lost or not found
   * @throws InterruptedException if an operation is interrupted
   */
  private String getCached(String url, Path cacheFile) throws IOException, InterruptedException {
    if (Files.exists(cacheFile)) {
      return Files.readString(cacheFile, StandardCharsets.UTF_8);
    }

    HttpRequest request =
        HttpRequest.newBuilder(URI.create(url))
            .header("User-Agent", USER_AGENT)
            .GET()
            .timeout(Duration.ofSeconds(20))
            .build();
    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 200) {
      throw new IOException("Nominatim answered with status code: " + response.statusCode());
    }
    Files.createDirectories(cacheDir);
    Files.writeString(cacheFile, response.body(), StandardCharsets.UTF_8);
    // Nominatim allows at most one request per second, only waits after a real request
    Thread.sleep(1000);
    return response.body();
  }

  /**
   * Turns a place name into a safe file name, replacing other characters with _
   *
   * @param place the place to clean up the name
   * @return a safe name to use in a file
   */
  private String fileNameFor(String place) {
    return place.replaceAll("[^\\p{N}\\p{L}]+", "_") + ".geojson";
  }
}

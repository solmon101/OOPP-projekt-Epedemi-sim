package oopp.project.epedemic_simulation.map;

import java.io.IOException;
import java.net.URI;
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

/** Client of the Nominatim API Can be used for areas and/or subareas */
public class NominatimClient {
  private static final String BASE_URL = "https://nominatim.openstreetmap.org/search";
  private static final String USER_AGENT = "EpidemicSimulator/1.0 (Chalmers student project)";
  private static final HttpClient client = HttpClient.newHttpClient();
  private static final String LOOKUP_URL =
      "https://nominatim.openstreetmap.org/lookup"
          + "?osm_ids=%s&format=geojson&polygon_geojson=1&polygon_threshold=0.0001";

  private final Path casheDir;

  /**
   * Initializes the cachepath
   *
   * @param cachePath the path of the cachedirectory
   */
  public NominatimClient(Path cachePath) {
    this.casheDir = cachePath;
  }

  /**
   * Fetch boundary data for a single area such as a city
   *
   * @param city name of the city to fetch data for
   * @return a string with geojsondata
   * @throws IOException if connection with API is lost or not found
   * @throws InterruptedException if an operation is interrupted
   */
  public String FetchBoundary(String city) throws IOException, InterruptedException {
    Path fileDir = casheDir.resolve(fileNameFor(city));
    String url =
        BASE_URL
            + "?q="
            + city
            + "&format=geojson&polygon_geojson=1&limit=5&polygon_threshold=0.0005&countrycodes=se";
    return getCached(url, fileDir);
  }

  /**
   * Fetch boundary geojson data for lists of areas
   *
   * @param relationIds list of openstreetmap relationId to fetch data for
   * @return List of {@link String} that contains all areas goejson data
   * @throws IOException if connection to API is lost or not found
   * @throws InterruptedException if an operation is intterupted
   */
  public List<String> lookup(List<Long> relationIds) throws IOException, InterruptedException {
    List<String> responses = new ArrayList<>();

    for (int i = 0; i < relationIds.size(); i += 50) {
      List<Long> batch = relationIds.subList(i, Math.min(i + 50, relationIds.size()));
      String osmIds = batch.stream().map(id -> "R" + id).collect(Collectors.joining(","));
      Path cacheFile =
          casheDir.resolve(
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
    HttpResponse<String> respnse = client.send(request, HttpResponse.BodyHandlers.ofString());

    if (respnse.statusCode() != 200) {
      throw new IOException("Nominatim answered with status code: " + respnse.statusCode());
    }
    Files.createDirectories(casheDir);
    Files.writeString(cacheFile, respnse.body(), StandardCharsets.UTF_8);
    Thread.sleep(1000);
    return respnse.body();
  }

  /**
   * Helper method for replacing special characters to underscores (_)
   *
   * @param place the place to clean up the name
   * @return the directory-acceptable name
   */
  private String fileNameFor(String place) {
    return place.replaceAll("[^\\p{N}\\p{L}]+", "_") + ".geojson";
  }
}

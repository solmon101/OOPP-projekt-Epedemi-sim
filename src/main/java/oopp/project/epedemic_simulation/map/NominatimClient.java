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

public class NominatimClient {
  private static final String BASE_URL = "https://nominatim.openstreetmap.org/search";
  private static final String USER_AGENT = "EpidemicSimulator/1.0 (Chalmers student project)";
  private static final HttpClient client = HttpClient.newHttpClient();
  private static final String LOOKUP_URL =
      "https://nominatim.openstreetmap.org/lookup"
          + "?osm_ids=%s&format=geojson&polygon_geojson=1&polygon_threshold=0.0001";

  private final Path casheDir;

  public NominatimClient(Path cachePath) {
    this.casheDir = cachePath;
  }

  public String FetchBoundary(String city) throws IOException, InterruptedException {
    Path fileDir = casheDir.resolve(fileNameFor(city));
    String url =
        BASE_URL
            + "?q="
            + city
            + "&format=geojson&polygon_geojson=1&limit=5&polygon_threshold=0.0005&countrycodes=se";
    return getCached(url, fileDir);
  }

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

  private String fileNameFor(String place) {
    return place.replaceAll("[^\\p{N}\\p{L}]+", "_") + ".geojson";
  }
}

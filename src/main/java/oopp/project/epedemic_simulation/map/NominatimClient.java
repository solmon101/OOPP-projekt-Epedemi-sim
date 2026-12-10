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

public class NominatimClient {
  private static final String BASE_URL = "https://nominatim.openstreetmap.org/search";
  private static final String USER_AGENT = "Epedemic Simulator {Chalmers project}";
  private static final HttpClient client = HttpClient.newHttpClient();

  private final Path cachePath;

  public NominatimClient(Path cachePath) {
    this.cachePath = cachePath;
  }

  public String FetchBoundary(String city) throws IOException, InterruptedException {
    Path cacheDir = this.cachePath.resolve(fileNameFor(city));
    if (Files.exists(cacheDir)) {
      return Files.readString(cacheDir, StandardCharsets.UTF_8);
    }

    HttpRequest request =
        HttpRequest.newBuilder(
                URI.create(
                    BASE_URL
                        + "?q="
                        + city
                        + "&format=geojson&polygon_geojson=1&limit=5&polygon_threshold=0.0005&countrycodes=se"))
            .header("User-Agent", USER_AGENT)
            .GET()
            .timeout(Duration.ofSeconds(20))
            .build();
    HttpResponse<String> respnse = client.send(request, HttpResponse.BodyHandlers.ofString());

    if (respnse.statusCode() != 200) {
      throw new IOException("Nominatim answered with status code: " + respnse.statusCode());
    }
    Files.createDirectories(cacheDir);
    Path file = cacheDir.resolve(fileNameFor(city) + ".geojson");
    Files.writeString(file, respnse.toString(), StandardCharsets.UTF_8);
    return respnse.body();
  }

  private String fileNameFor(String place) {
    return place.replaceAll("[^\\p{N}\\p{L}]+", "_");
  }
}

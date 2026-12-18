package oopp.project.epedemic_simulation.map;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests the client through its cache, so no network is needed. If a test ever reaches Nominatim,
 * the cache file name or batching has changed.
 */
class NominatimClientTest {

  @TempDir Path cacheDir;

  @Test
  void searchAnswerComesFromTheCache() throws Exception {
    Files.writeString(cacheDir.resolve("Testby.geojson"), "cached search");
    assertEquals("cached search", new NominatimClient(cacheDir).FetchBoundary("Testby"));
  }

  @Test
  void swedishLettersAreKeptInTheCacheFileName() throws Exception {
    Files.writeString(cacheDir.resolve("Göteborg.geojson"), "cached Göteborg");
    assertEquals("cached Göteborg", new NominatimClient(cacheDir).FetchBoundary("Göteborg"));
  }

  @Test
  void otherCharactersBecomeUnderscores() throws Exception {
    Files.writeString(cacheDir.resolve("Göteborgs_kommun.geojson"), "cached kommun");
    assertEquals("cached kommun", new NominatimClient(cacheDir).FetchBoundary("Göteborgs kommun"));
  }

  @Test
  void lookupSendsIdsInBatchesOf50() throws Exception {
    // 120 ids give three batches: 1–50, 51–100 and 101–120
    Files.writeString(cacheDir.resolve("lookup_1_50.geojson"), "batch 1");
    Files.writeString(cacheDir.resolve("lookup_51_100.geojson"), "batch 2");
    Files.writeString(cacheDir.resolve("lookup_101_120.geojson"), "batch 3");
    List<Long> ids = LongStream.rangeClosed(1, 120).boxed().toList();

    List<String> answers = new NominatimClient(cacheDir).lookup(ids);

    assertEquals(List.of("batch 1", "batch 2", "batch 3"), answers);
  }

  @Test
  void lookupOfNoIdsReturnsNothing() throws Exception {
    assertTrue(new NominatimClient(cacheDir).lookup(List.of()).isEmpty());
  }
}

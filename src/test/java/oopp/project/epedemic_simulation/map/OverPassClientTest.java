package oopp.project.epedemic_simulation.map;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests the client through its cache, so no network is needed: a cached answer is placed where the
 * client looks for it.
 */
class OverPassClientTest {

  @TempDir Path cacheDir;

  private void cache(long cityId, int level, String json) throws IOException {
    Files.writeString(
        cacheDir.resolve("overpass_" + cityId + "_adminLevel_" + level + ".json"), json);
  }

  @Test
  void rejectsNullCacheDirectory() {
    assertThrows(NullPointerException.class, () -> new OverPassClient(null));
  }

  @Test
  void readsNamedAreasFromTheCache() throws Exception {
    cache(
        100,
        10,
        """
        {"elements":[
          {"type":"relation","id":1,"tags":{"name":"Askim","admin_level":"10"}},
          {"type":"relation","id":2,"tags":{"name":"Billdal"}}
        ]}
        """);
    List<OsmArea> areas = new OverPassClient(cacheDir).findSubareas(100, 10);
    assertEquals(List.of(new OsmArea(1, "Askim"), new OsmArea(2, "Billdal")), areas);
  }

  @Test
  void skipsAreasWithoutNameOrTags() throws Exception {
    cache(
        100,
        10,
        """
        {"elements":[
          {"type":"relation","id":1},
          {"type":"relation","id":2,"tags":{"admin_level":"10"}},
          {"type":"relation","id":3,"tags":{"name":"Majorna"}}
        ]}
        """);
    assertEquals(
        List.of(new OsmArea(3, "Majorna")), new OverPassClient(cacheDir).findSubareas(100, 10));
  }

  @Test
  void largeIdsAreReadAsLong() throws Exception {
    cache(100, 10, "{\"elements\":[{\"id\":9876543210,\"tags\":{\"name\":\"Big\"}}]}");
    assertEquals(9_876_543_210L, new OverPassClient(cacheDir).findSubareas(100, 10).get(0).id());
  }

  @Test
  void emptyAnswerMeansNoDistricts() throws Exception {
    cache(100, 10, "{\"elements\":[]}");
    assertTrue(new OverPassClient(cacheDir).findSubareas(100, 10).isEmpty());
  }

  @Test
  void timeoutRemarkIsAnError() throws Exception {
    cache(
        100,
        10,
        "{\"remark\":\"runtime error: Query timed out in \\\"query\\\" at line 3\",\"elements\":[]}");
    assertThrows(IOException.class, () -> new OverPassClient(cacheDir).findSubareas(100, 10));
  }

  @Test
  void cacheFilesDependOnCityAndLevel() throws Exception {
    cache(100, 9, "{\"elements\":[{\"id\":1,\"tags\":{\"name\":\"Level nine\"}}]}");
    cache(100, 10, "{\"elements\":[{\"id\":2,\"tags\":{\"name\":\"Level ten\"}}]}");
    OverPassClient client = new OverPassClient(cacheDir);
    assertEquals("Level nine", client.findSubareas(100, 9).get(0).name());
    assertEquals("Level ten", client.findSubareas(100, 10).get(0).name());
  }
}

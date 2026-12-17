package oopp.project.epedemic_simulation.map;

import java.util.ArrayList;
import java.util.List;

/**
 * Class for changing (lat, lon) coordinates to a flat screen This uses equirectangular projection
 */
public class MapProjection {
  private final double minLon;
  private final double maxLat;
  private final double cosFactor;

  private static final int DM_PER_LONGITUDE_AT_ECUATOR = 1113200;
  private static final int DM_PER_LATITUDE = 1105749;

  /**
   * Gets the minimum longitude, maximum latitude, and the cosinefactor for the latitude These
   * values are for the projection
   *
   * @param coordinateList list of rings with coordinates (lat, lon)
   */
  public MapProjection(List<List<double[]>> coordinateList) {
    if (coordinateList.isEmpty()) {
      throw new IllegalArgumentException("List is empty");
    }
    double minLon = Double.MAX_VALUE;
    double maxLat = -Double.MAX_VALUE;
    double minLat = Double.MAX_VALUE;
    for (List<double[]> coordList : coordinateList) {
      for (double[] coordPair : coordList) {
        minLat = Math.min(minLat, coordPair[1]);
        minLon = Math.min(minLon, coordPair[0]);
        maxLat = Math.max(maxLat, coordPair[1]);
      }
    }
    this.minLon = minLon;
    this.maxLat = maxLat;
    this.cosFactor = Math.cos(Math.toRadians((maxLat + minLat) / 2));
  }

  /**
   * Changes from (lat, lon) coordinates ot flat a projection
   *
   * @param lon the longitude coordinate
   * @param lat the latitude coordinate
   * @return the new coordinates
   */
  public double[] toWorld(double lon, double lat) {
    double[] worldCoordinates = new double[2];
    worldCoordinates[0] = (lon - minLon) * DM_PER_LONGITUDE_AT_ECUATOR * cosFactor;
    worldCoordinates[1] = (maxLat - lat) * DM_PER_LATITUDE;
    return worldCoordinates;
  }

  /**
   * changes from a list of rings of coordinates (lat, lon) to a list of rings of projected
   * coordinates
   *
   * @param coordsList the list of rings of coordinates
   * @return the new list of rings of coordinates
   */
  public List<List<double[]>> toWorld(List<List<double[]>> coordsList) {
    List<List<double[]>> listList = new ArrayList<>();
    for (List<double[]> list : coordsList) {
      List<double[]> coordList = new ArrayList<>();
      for (double[] pair : list) {
        coordList.add(toWorld(pair[0], pair[1]));
      }
      listList.add(coordList);
    }
    return listList;
  }
}

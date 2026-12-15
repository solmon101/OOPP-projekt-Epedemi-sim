package oopp.project.epedemic_simulation.map;

import oopp.project.epedemic_simulation.model.geometry.PolygonArea;
import oopp.project.epedemic_simulation.model.region.CompositeRegion;
import oopp.project.epedemic_simulation.model.region.District;
import oopp.project.epedemic_simulation.model.region.Region;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CityLoader {
    private final NominatimClient nominatimClient;
    private final OverPassClient overPassClient;
    private final GeoJsonParser parser = new GeoJsonParser();

    public CityLoader(Path cacheDir){
        this.nominatimClient = new NominatimClient(cacheDir);
        this.overPassClient = new OverPassClient();
    }

    public CompositeRegion load(String city, int adminLevel) throws IOException, InterruptedException {
        String cityGeoJson = nominatimClient.FetchBoundary(city);
        long cityId = parser.relationID(cityGeoJson);
        List<OsmArea> subareas = overPassClient.findSubareas(cityId, adminLevel);
        if(subareas.isEmpty()){
            NamedBoundary whole =new NamedBoundary(city, parser.firstBoundary(cityGeoJson));
            return buildRegion(city, List.of(whole));
        }

        List<Long> ids = subareas.stream().map(OsmArea::id).toList();
        List<NamedBoundary> boundaries = new ArrayList<>();
        for(String json : nominatimClient.lookup(ids)){
            boundaries.addAll(parser.allBoundaries(json));
        }
        return buildRegion(city, boundaries);
    }

    private CompositeRegion buildRegion(String name, List<NamedBoundary> boundaries){
        List<List<double[]>> allRings = new ArrayList<>();
        for(NamedBoundary b : boundaries){
            allRings.addAll(b.rings());
        }
        MapProjection projection = new MapProjection(allRings);

        List<Region> districts = new ArrayList<>();
        for(NamedBoundary b : boundaries){
            PolygonArea border = new PolygonArea(projection.toWorld(b.rings()));
            districts.add(new District(b.name(), border));
        }

        return new CompositeRegion(name, districts);
    }
}

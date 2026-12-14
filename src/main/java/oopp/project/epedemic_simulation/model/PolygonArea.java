package oopp.project.epedemic_simulation.model;

import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PolygonArea implements Area{
    private final Path2D shape = new Path2D.Double(Path2D.WIND_EVEN_ODD);
    private final List<int[]> ringXs = new ArrayList<>();
    private final List<int[]> ringYs = new ArrayList<>();
    private final Bounds boundingBox;

    private static final int MAX_TRIES = 100000;

    public PolygonArea(List<List<double[]>> polygons){
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for(List<double[]> polygon : polygons){
            if(polygon.size() <= 2) { continue; }
            int[] xs = new int[polygon.size()];
            int[] ys = new int[polygon.size()];
            for(int i = 0; i < polygon.size(); i++){
                int x = (int) Math.round(polygon.get(i)[0]);
                int y = (int) Math.round(polygon.get(i)[1]);
                if(i == 0){
                    shape.moveTo(x, y);
                }
                else {
                    shape.lineTo(x, y);
                }
                xs[i] = x;
                ys[i] = y;
                minX = Math.min(x, minX);
                maxX = Math.max(x, maxX);
                minY = Math.min(y, minY);
                maxY = Math.max(y, maxY);
            }
            shape.closePath();
            ringXs.add(xs);
            ringYs.add(ys);
        }
        if(ringXs.isEmpty()){
            throw new IllegalArgumentException("The polygon has no coordinates");
        }
        boundingBox = new Bounds(minX, maxX, minY, maxY);
        if(boundingBox.getWidth() == 0 || boundingBox.getHeigth() == 0){
            throw new IllegalArgumentException("The polygon has no area");
        }
    }

    @Override
    public boolean contains(int x, int y) {
        return shape.contains(x, y);
    }

    @Override
    public int[] randomPoint(Random random) {
        for(int i = 0; i < MAX_TRIES; i++){
            int[] point = boundingBox.randomPoint(random);
            if(this.contains(point[0], point[1])){ return point; }
        }
        throw new IllegalStateException("Could not find any point inside polygon");
    }

    @Override
    public Bounds getBoundingBox() {
        return boundingBox;
    }

    @Override
    public void forEachRing(RingVisitor visitor) {
        for(int i = 0; i < ringXs.size(); i++){
            visitor.visit(ringXs.get(i).clone(), ringYs.get(i).clone());
        }
    }
}

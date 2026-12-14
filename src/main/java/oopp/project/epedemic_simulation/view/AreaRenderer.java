package oopp.project.epedemic_simulation.view;

import java.util.Arrays;

import static com.raylib.Raylib.*;
import static com.raylib.Colors.*;

public class AreaRenderer {
    public void draw(int[] xs, int[] ys){
        if(xs.length < 3){
            throw new IllegalArgumentException("Not valid area");
        }
        for(int i = 0; i < xs.length-1; i++){
            DrawLine(xs[i], xs[i+1], ys[i], ys[i+1], BLACK);
        }
        DrawLine(xs[xs.length-1], xs[0], ys[ys.length-1], ys[0], BLACK);
    }
}

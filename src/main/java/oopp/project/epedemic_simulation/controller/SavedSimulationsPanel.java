package oopp.project.epedemic_simulation.controller;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SavedSimulationsPanel extends Widget {

  private static final int FONT_SIZE = 18;
  private final List<String> savedSimulations = new ArrayList<>();

  public void addSavedSimulation(String fileName) {
    savedSimulations.add(fileName);
  }

  public int getSavedCount() {
    return savedSimulations.size();
  }

  @Override
  public int preferredHeight() {
    return 250;
  }

  @Override
  public void handleInput() {
    int mouseX = GetMouseX();
    int mouseY = GetMouseY();

    if (IsMouseButtonPressed(MOUSE_BUTTON_LEFT)) {
      for (int i = 0; i < savedSimulations.size(); i++) {
        int buttonX = x + 10;
        int buttonY = y + 45 + i * 30;
        int buttonWidth = width - 20;
        int buttonHeight = 24;

        if (mouseX >= buttonX
            && mouseX <= buttonX + buttonWidth
            && mouseY >= buttonY
            && mouseY <= buttonY + buttonHeight) {
          try {
            Desktop.getDesktop().open(new File(savedSimulations.get(i)));
          } catch (IOException e) {
            System.out.println("Could not open CSV file: " + e.getMessage());
          }
        }
      }
    }
  }

  @Override
  public void draw() {
    DrawRectangle(x, y, width, height, RAYWHITE);
    DrawRectangleLines(x, y, width, height, DARKGRAY);

    DrawText("Saved simulations", x + 10, y + 10, FONT_SIZE, BLACK);

    if (savedSimulations.isEmpty()) {
      DrawText("No saved simulations yet", x + 10, y + 45, 14, DARKGRAY);
    } else {
      for (int i = 0; i < savedSimulations.size(); i++) {
        int buttonX = x + 10;
        int buttonY = y + 45 + i * 30;
        int buttonWidth = width - 20;
        int buttonHeight = 24;

        DrawRectangle(buttonX, buttonY, buttonWidth, buttonHeight, LIGHTGRAY);
        DrawRectangleLines(buttonX, buttonY, buttonWidth, buttonHeight, DARKGRAY);

        String name = "Simulation " + (i + 1) + " - Open CSV";
        DrawText(name, buttonX + 5, buttonY + 5, 14, BLACK);
      }
    }
  }
}

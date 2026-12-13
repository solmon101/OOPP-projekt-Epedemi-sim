package oopp.project.epedemic_simulation.controller;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import java.util.function.Supplier;

public class Button extends Controller {

  private final Supplier<String> label;
  private final Runnable onClick;
  private boolean hovered = false;

  public Button(Supplier<String> label, Runnable onClick) {
    this.label = label;
    this.onClick = onClick;
  }

  @Override
  public void handleInput(Mouse mouse) {
    hovered = bounds().contains(mouse.x(), mouse.y());
    if (hovered && mouse.pressed()) onClick.run();
  }

  public String label() {
    return label.get();
  }

  public boolean isHovered() {
    return hovered;
  }
}

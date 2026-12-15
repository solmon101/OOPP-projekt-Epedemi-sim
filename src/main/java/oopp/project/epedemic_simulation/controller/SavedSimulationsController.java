package oopp.project.epedemic_simulation.controller;

import static com.raylib.Raylib.*;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import oopp.project.epedemic_simulation.view.SavedSimulationsView;

public class SavedSimulationsController implements WidgetController {
  private final SavedSimulationsView view;
  private final Supplier<List<String>> fileNames;
  private final Consumer<String> onOpen;

  public SavedSimulationsController(
      SavedSimulationsView view, Supplier<List<String>> fileNames, Consumer<String> onOpen) {
    this.view = view;
    this.fileNames = fileNames;
    this.onOpen = onOpen;
  }

  @Override
  public void handleInput() {
    if (!IsMouseButtonPressed(MOUSE_BUTTON_LEFT)) return;

    int i = view.itemAt(GetMouseX(), GetMouseY());
    if (i >= 0) {
      onOpen.accept(fileNames.get().get(i));
    }
  }
}

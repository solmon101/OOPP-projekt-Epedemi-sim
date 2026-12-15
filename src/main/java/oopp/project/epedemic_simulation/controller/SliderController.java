package oopp.project.epedemic_simulation.controller;

import static com.raylib.Raylib.*;

import java.util.function.Consumer;
import oopp.project.epedemic_simulation.view.SliderView;

public class SliderController implements WidgetController {
  private final SliderView view;
  private final Consumer<Float> onChange;

  public SliderController(SliderView view, Consumer<Float> onChange) {
    this.view = view;
    this.onChange = onChange;
  }

  @Override
  public void handleInput() {
    int mx = GetMouseX();
    int my = GetMouseY();

    if (IsMouseButtonPressed(MOUSE_BUTTON_LEFT) && view.onTrack(mx, my)) {
      view.setDragging(true);
    }
    if (IsMouseButtonReleased(MOUSE_BUTTON_LEFT)) {
      view.setDragging(false);
    }

    if (view.isDragging()) {
      float newValue = view.valueAt(mx);
      if (newValue != view.getValue()) {
        view.setValue(newValue);
        onChange.accept(newValue);
      }
    }
  }
}

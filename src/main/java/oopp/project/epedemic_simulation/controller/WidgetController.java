package oopp.project.epedemic_simulation.controller;

/**
 * Controller for a single UI widget.
 *
 * <p>Implementations translate user input (such as mouse position and clicks) into changes on their
 * associated view and into application actions. Controllers are polled once per frame, so {@link
 * #handleInput()} is expected to be called from the main loop before the widget's view is drawn.
 */
public interface WidgetController {
  /**
   * Polls the current input state and reacts to it.
   *
   * <p>Called once per frame. Implementations should update their view's state (for example, hover
   * or pressed highlighting) and trigger any actions caused by input that occurred this frame.
   * Implementations should not perform rendering.
   */
  void handleInput();
}

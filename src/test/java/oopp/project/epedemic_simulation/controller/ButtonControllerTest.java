package oopp.project.epedemic_simulation.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.view.ButtonView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link ButtonController}.
 *
 * <p>The tests use a hand-written fake {@link ButtonView} that reports a configurable hover state
 * and records the calls made to it, so the controller's behavior can be checked without drawing
 * anything. They cover how the hover state is passed on to the view and that the click callback is
 * not run when the button is only hovered.
 *
 * @see ButtonController
 */
class ButtonControllerTest {

  /**
   * Hand-written fake view that records what the controller does to it.
   *
   * <p>{@link #contains(int, int)} returns the value of {@link #over} and counts its calls, and
   * {@link #setHovered(boolean)} records each value it receives in {@link #hoverHistory} instead of
   * changing the view.
   */
  private static class FakeButtonView extends ButtonView {
    boolean over;
    int containsCalls;
    final List<Boolean> hoverHistory = new ArrayList<>();

    FakeButtonView() {
      super(() -> "test");
    }

    /**
     * Records the call and returns the configured hover value instead of doing real hit testing.
     *
     * @param x the x coordinate (ignored)
     * @param y the y coordinate (ignored)
     * @return the current value of {@link #over}
     */
    @Override
    public boolean contains(int x, int y) {
      containsCalls++;
      return over;
    }

    @Override
    public void setHovered(boolean hovered) {
      hoverHistory.add(hovered);
    }
  }

  private FakeButtonView view;
  private int clicks;
  private ButtonController controller;

  @BeforeEach
  void setUp() {
    view = new FakeButtonView();
    clicks = 0;
    controller = new ButtonController(view, () -> clicks++);
  }

  /** When the mouse is over the button, the view is told it is hovered. */
  @Test
  void hoveringSetsHoveredTrue() {
    view.over = true;
    controller.handleInput();
    assertEquals(List.of(true), view.hoverHistory);
  }

  /** When the mouse is not over the button, the view is told it is not hovered. */
  @Test
  void notHoveringSetsHoveredFalse() {
    view.over = false;
    controller.handleInput();
    assertEquals(List.of(false), view.hoverHistory);
  }

  /** The controller checks whether the mouse is over the button exactly once per call. */
  @Test
  void asksViewIfMouseIsOverButtonOncePerCall() {
    controller.handleInput();
    assertEquals(1, view.containsCalls);
  }

  /** The hover state is recomputed on every call, so it follows changes between calls. */
  @Test
  void hoverStateUpdatesOnEveryCall() {
    view.over = true;
    controller.handleInput();
    view.over = false;
    controller.handleInput();
    assertEquals(List.of(true, false), view.hoverHistory);
  }

  /** Hovering alone, without a mouse press, does not run the click callback. */
  @Test
  void hoveringWithoutClickDoesNotRunCallback() {
    view.over = true;
    controller.handleInput();
    assertEquals(0, clicks);
  }
}

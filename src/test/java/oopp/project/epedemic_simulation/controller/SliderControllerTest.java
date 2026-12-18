package oopp.project.epedemic_simulation.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.view.SliderView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link SliderController}.
 *
 * <p>The tests use a real {@link SliderView} and position it so that the mouse at x = 0 is at a
 * chosen fraction along the track, or far to either side of it. The dragging state is set directly
 * on the view. They cover how the value follows the mouse while dragging, when the change callback
 * is run, clamping at both ends of the track, and that nothing happens while the slider is not
 * being dragged.
 *
 * <p>The press and release events themselves are not covered, because raylib's {@code
 * IsMouseButtonPressed} and {@code IsMouseButtonReleased} are static native calls that cannot be
 * made to return true in these tests.
 *
 * @see SliderController
 */
class SliderControllerTest {

  private static final float MIN = 0f;
  private static final float MAX = 10f;
  private static final int WIDTH = 100;
  private static final int HEIGHT = 30;
  private static final float DELTA = 1e-6f;

  private SliderView view;
  private List<Float> changes;
  private SliderController controller;

  /** Creates a fresh slider starting at {@link #MIN}, change list and controller before each test. */
  @BeforeEach
  void setUp() {
    view = new SliderView("Speed", MIN, MAX, 0f);
    changes = new ArrayList<>();
    controller = new SliderController(view, changes::add);
  }

  /**
   * Places the slider so the mouse at x = 0 is at the given fraction (0..1) along the track, which
   * makes valueAt(0) equal MIN + fraction * (MAX - MIN).
   */
  private void placeMouseAtFraction(float fraction) {
    int x = Math.round(-fraction * WIDTH);
    view.setBounds(x, 100, WIDTH, HEIGHT);
  }

  /** When the slider is not being dragged, the value is unchanged and the callback is not run. */
  @Test
  void notDraggingDoesNotChangeValueOrCallOnChange() {
    placeMouseAtFraction(0.5f);
    view.setDragging(false);

    controller.handleInput();

    assertEquals(0f, view.getValue(), DELTA);
    assertTrue(changes.isEmpty());
  }

  /** While dragging, the slider's value is set from the mouse position. */
  @Test
  void draggingUpdatesValueToMousePosition() {
    placeMouseAtFraction(0.5f);
    view.setDragging(true);

    controller.handleInput();

    assertEquals(5f, view.getValue(), DELTA);
  }

  /** While dragging, the change callback is run once with the new value. */
  @Test
  void draggingCallsOnChangeWithNewValue() {
    placeMouseAtFraction(0.5f);
    view.setDragging(true);

    controller.handleInput();

    assertEquals(1, changes.size());
    assertEquals(5f, changes.get(0), DELTA);
  }

  /** If the mouse position gives the value the slider already has, the callback is not run. */
  @Test
  void draggingWithUnchangedValueDoesNotCallOnChange() {
    view.setValue(5f);
    placeMouseAtFraction(0.5f);
    view.setDragging(true);

    controller.handleInput();

    assertTrue(changes.isEmpty());
    assertEquals(5f, view.getValue(), DELTA);
  }

  /** Dragging twice at the same position runs the callback only the first time. */
  @Test
  void draggingTwiceAtSamePositionCallsOnChangeOnce() {
    placeMouseAtFraction(0.5f);
    view.setDragging(true);

    controller.handleInput();
    controller.handleInput();

    assertEquals(1, changes.size());
  }

  /** Moving the mouse to a new position while dragging runs the callback again. */
  @Test
  void draggingToNewPositionCallsOnChangeAgain() {
    view.setDragging(true);

    placeMouseAtFraction(0.5f);
    controller.handleInput();
    placeMouseAtFraction(0.2f);
    controller.handleInput();

    assertEquals(2, changes.size());
    assertEquals(5f, changes.get(0), DELTA);
    assertEquals(2f, changes.get(1), DELTA);
    assertEquals(2f, view.getValue(), DELTA);
  }

  /** Dragging with the mouse to the right of the track sets the value to the maximum. */
  @Test
  void draggingPastRightEndClampsToMax() {
    view.setBounds(-500, 100, WIDTH, HEIGHT); // mouse is far right of the track
    view.setDragging(true);

    controller.handleInput();

    assertEquals(MAX, view.getValue(), DELTA);
    assertEquals(MAX, changes.get(0), DELTA);
  }

  /** Dragging with the mouse to the left of the track sets the value to the minimum. */
  @Test
  void draggingPastLeftEndClampsToMin() {
    view.setValue(5f);
    view.setBounds(500, 100, WIDTH, HEIGHT); // mouse is far left of the track
    view.setDragging(true);

    controller.handleInput();

    assertEquals(MIN, view.getValue(), DELTA);
    assertEquals(MIN, changes.get(0), DELTA);
  }

  /** Without a release event, the slider is still being dragged after the controller runs. */
  @Test
  void stillDraggingAfterHandleInputWhenNothingIsReleased() {
    placeMouseAtFraction(0.5f);
    view.setDragging(true);

    controller.handleInput();

    assertTrue(view.isDragging());
  }

  /** Having the mouse over the track is not enough to start dragging; a press is also needed. */
  @Test
  void mouseOnTrackWithoutPressDoesNotStartDragging() {
    view.setBounds(0, -28, WIDTH, HEIGHT); // track centre is at y = 0, so the mouse is on the track
    assertTrue(view.onTrack(0, 0), "test setup: mouse should be on the track");

    controller.handleInput();

    assertFalse(view.isDragging());
    assertTrue(changes.isEmpty());
  }
}

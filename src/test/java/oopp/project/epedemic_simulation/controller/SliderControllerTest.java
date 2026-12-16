package oopp.project.epedemic_simulation.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.view.SliderView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SliderControllerTest {

    private static final float MIN = 0f;
    private static final float MAX = 10f;
    private static final int WIDTH = 100;
    private static final int HEIGHT = 30;
    private static final float DELTA = 1e-6f;

    private SliderView view;
    private List<Float> changes;
    private SliderController controller;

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

    @Test
    void notDraggingDoesNotChangeValueOrCallOnChange() {
        placeMouseAtFraction(0.5f);
        view.setDragging(false);

        controller.handleInput();

        assertEquals(0f, view.getValue(), DELTA);
        assertTrue(changes.isEmpty());
    }

    @Test
    void draggingUpdatesValueToMousePosition() {
        placeMouseAtFraction(0.5f);
        view.setDragging(true);

        controller.handleInput();

        assertEquals(5f, view.getValue(), DELTA);
    }

    @Test
    void draggingCallsOnChangeWithNewValue() {
        placeMouseAtFraction(0.5f);
        view.setDragging(true);

        controller.handleInput();

        assertEquals(1, changes.size());
        assertEquals(5f, changes.get(0), DELTA);
    }

    @Test
    void draggingWithUnchangedValueDoesNotCallOnChange() {
        view.setValue(5f);
        placeMouseAtFraction(0.5f);
        view.setDragging(true);

        controller.handleInput();

        assertTrue(changes.isEmpty());
        assertEquals(5f, view.getValue(), DELTA);
    }

    @Test
    void draggingTwiceAtSamePositionCallsOnChangeOnce() {
        placeMouseAtFraction(0.5f);
        view.setDragging(true);

        controller.handleInput();
        controller.handleInput();

        assertEquals(1, changes.size());
    }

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

    @Test
    void draggingPastRightEndClampsToMax() {
        view.setBounds(-500, 100, WIDTH, HEIGHT); // mouse is far right of the track
        view.setDragging(true);

        controller.handleInput();

        assertEquals(MAX, view.getValue(), DELTA);
        assertEquals(MAX, changes.get(0), DELTA);
    }

    @Test
    void draggingPastLeftEndClampsToMin() {
        view.setValue(5f);
        view.setBounds(500, 100, WIDTH, HEIGHT); // mouse is far left of the track
        view.setDragging(true);

        controller.handleInput();

        assertEquals(MIN, view.getValue(), DELTA);
        assertEquals(MIN, changes.get(0), DELTA);
    }

    @Test
    void stillDraggingAfterHandleInputWhenNothingIsReleased() {
        placeMouseAtFraction(0.5f);
        view.setDragging(true);

        controller.handleInput();

        assertTrue(view.isDragging());
    }

    @Test
    void mouseOnTrackWithoutPressDoesNotStartDragging() {
        view.setBounds(0, -28, WIDTH, HEIGHT); // track centre is at y = 0, so the mouse is on the track
        assertTrue(view.onTrack(0, 0), "test setup: mouse should be on the track");

        controller.handleInput();

        assertFalse(view.isDragging());
        assertTrue(changes.isEmpty());
    }

    // Not tested: the press and release events themselves, meaning
    //  - pressing the left button on the track starts dragging
    //  - pressing the left button off the track does not start dragging
    //  - releasing the left button stops dragging
    // Raylib's IsMouseButtonPressed and IsMouseButtonReleased are static native calls, so they
    // can't be made to return true here without a mocking tool or a change to SliderController.
}
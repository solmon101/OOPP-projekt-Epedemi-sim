package oopp.project.epedemic_simulation.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.view.ButtonView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


class ButtonControllerTest {

    /** Hand-written fake view that records what the controller does to it. */
    private static class FakeButtonView extends ButtonView {
        boolean over;
        int containsCalls;
        final List<Boolean> hoverHistory = new ArrayList<>();

        FakeButtonView() {
            super(() -> "test");
        }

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

    @Test
    void hoveringSetsHoveredTrue() {
        view.over = true;
        controller.handleInput();
        assertEquals(List.of(true), view.hoverHistory);
    }

    @Test
    void notHoveringSetsHoveredFalse() {
        view.over = false;
        controller.handleInput();
        assertEquals(List.of(false), view.hoverHistory);
    }

    @Test
    void asksViewIfMouseIsOverButtonOncePerCall() {
        controller.handleInput();
        assertEquals(1, view.containsCalls);
    }

    @Test
    void hoverStateUpdatesOnEveryCall() {
        view.over = true;
        controller.handleInput();
        view.over = false;
        controller.handleInput();
        assertEquals(List.of(true, false), view.hoverHistory);
    }

    @Test
    void hoveringWithoutClickDoesNotRunCallback() {
        view.over = true;
        controller.handleInput();
        assertEquals(0, clicks);
    }

}
package oopp.project.epedemic_simulation.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.view.DropDownView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DropDownControllerTest {

    private static final int WIDTH = 100;
    private static final int HEIGHT = 30;

    /** Real DropDownView, but it records every hovered-option index the controller sets. */
    private static class RecordingDropDownView extends DropDownView {
        final List<Integer> hoverHistory = new ArrayList<>();

        RecordingDropDownView() {
            super("A", "B", "C");
        }

        @Override
        public void setHoveredOption(int index) {
            hoverHistory.add(index);
            super.setHoveredOption(index);
        }
    }

    private RecordingDropDownView view;
    private List<Integer> selections;
    private DropDownController controller;

    @BeforeEach
    void setUp() {
        view = new RecordingDropDownView();
        selections = new ArrayList<>();
        controller = new DropDownController(view, selections::add);
    }

    /** Places the dropdown so that the mouse at (0, 0) is over the main box. */
    private void placeBoxUnderMouse() {
        view.setBounds(0, 0, WIDTH, HEIGHT);
    }

    /** Places the dropdown so that the mouse at (0, 0) is over the option with the given index. */
    private void placeOptionUnderMouse(int index) {
        view.setBounds(0, -HEIGHT * (index + 1), WIDTH, HEIGHT);
        assertEquals(index, view.optionAt(0, 0), "test setup: option should be under the mouse");
    }

    /** Places the dropdown far away from the mouse. */
    private void placeAwayFromMouse() {
        view.setBounds(500, 500, WIDTH, HEIGHT);
    }

    @Test
    void closedDropdownHasNoHoveredOption() {
        placeOptionUnderMouse(0);
        view.setOpen(false);

        controller.handleInput();

        assertEquals(List.of(-1), view.hoverHistory);
    }

    @Test
    void openDropdownHoversFirstOptionUnderMouse() {
        placeOptionUnderMouse(0);
        view.setOpen(true);

        controller.handleInput();

        assertEquals(List.of(0), view.hoverHistory);
    }

    @Test
    void openDropdownHoversLastOptionUnderMouse() {
        placeOptionUnderMouse(2);
        view.setOpen(true);

        controller.handleInput();

        assertEquals(List.of(2), view.hoverHistory);
    }

    @Test
    void openDropdownWithMouseAwayHasNoHoveredOption() {
        placeAwayFromMouse();
        view.setOpen(true);

        controller.handleInput();

        assertEquals(List.of(-1), view.hoverHistory);
    }

    @Test
    void hoveredOptionUpdatesOnEveryCall() {
        view.setOpen(true);

        placeOptionUnderMouse(1);
        controller.handleInput();
        placeAwayFromMouse();
        controller.handleInput();

        assertEquals(List.of(1, -1), view.hoverHistory);
    }

    @Test
    void noClickDoesNotOpenClosedDropdown() {
        placeBoxUnderMouse();
        view.setOpen(false);

        controller.handleInput();

        assertFalse(view.isOpen());
    }

    @Test
    void noClickDoesNotCloseOpenDropdown() {
        placeBoxUnderMouse();
        view.setOpen(true);

        controller.handleInput();

        assertTrue(view.isOpen());
    }

    @Test
    void noClickDoesNotSelectOptionOrCallOnSelect() {
        placeOptionUnderMouse(2);
        view.setOpen(true);

        controller.handleInput();

        assertEquals(0, view.getSelected());
        assertTrue(selections.isEmpty());
        assertTrue(view.isOpen());
    }

    // Not tested: everything inside the click branch of handleInput(), meaning
    //  - clicking the box toggles the dropdown open and closed
    //  - clicking an option selects it and calls onSelect
    //  - clicking the already selected option does not call onSelect
    //  - clicking outside closes the dropdown
    // Raylib's IsMouseButtonPressed is a static native call, so it can't be made to return true
    // here without a mocking tool or a change to DropDownController.
}
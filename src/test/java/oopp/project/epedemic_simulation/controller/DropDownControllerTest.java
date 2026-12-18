package oopp.project.epedemic_simulation.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.view.DropDownView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link DropDownController}.
 *
 * <p>The tests use a {@link DropDownView} subclass that records every hovered-option index set by
 * the controller, and they position the view so that the mouse at (0, 0) is over the box, over a
 * chosen option, or far away from the drop-down. They cover the hover behavior and that nothing
 * is opened, closed or selected when the mouse button is not pressed.
 *
 * <p>The click handling is not covered, because raylib's {@code IsMouseButtonPressed} is a static
 * native call that cannot be made to return true in these tests.
 *
 * @see DropDownController
 */
class DropDownControllerTest {

  private static final int WIDTH = 100;
  private static final int HEIGHT = 30;

  /**
   * Real DropDownView, but it records every hovered-option index the controller sets.
   *
   * <p>It has the options "A", "B" and "C". Each value passed to {@link #setHoveredOption(int)} is
   * added to {@link #hoverHistory} before being passed on to the real implementation.
   */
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

  /** Creates a fresh view, selection list and controller before each test. */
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

  /** A closed drop-down never has a hovered option, even if the mouse is over an option's area. */
  @Test
  void openDropdownHoversFirstOptionUnderMouse() {
    placeOptionUnderMouse(0);
    view.setOpen(true);

    controller.handleInput();

    assertEquals(List.of(0), view.hoverHistory);
  }

  /** An open drop-down hovers the first option when the mouse is over it. */
  @Test
  void openDropdownHoversLastOptionUnderMouse() {
    placeOptionUnderMouse(2);
    view.setOpen(true);

    controller.handleInput();

    assertEquals(List.of(2), view.hoverHistory);
  }

  /** An open drop-down hovers the last option when the mouse is over it. */
  @Test
  void openDropdownWithMouseAwayHasNoHoveredOption() {
    placeAwayFromMouse();
    view.setOpen(true);

    controller.handleInput();

    assertEquals(List.of(-1), view.hoverHistory);
  }

  /** An open drop-down has no hovered option when the mouse is not over any option. */
  @Test
  void hoveredOptionUpdatesOnEveryCall() {
    view.setOpen(true);

    placeOptionUnderMouse(1);
    controller.handleInput();
    placeAwayFromMouse();
    controller.handleInput();

    assertEquals(List.of(1, -1), view.hoverHistory);
  }

  /** The hovered option is recomputed on every call, so it follows changes between calls. */
  @Test
  void noClickDoesNotOpenClosedDropdown() {
    placeBoxUnderMouse();
    view.setOpen(false);

    controller.handleInput();

    assertFalse(view.isOpen());
  }

  /** Without a mouse press, a closed drop-down stays closed even if the mouse is over the box. */
  @Test
  void noClickDoesNotCloseOpenDropdown() {
    placeBoxUnderMouse();
    view.setOpen(true);

    controller.handleInput();

    assertTrue(view.isOpen());
  }

  /**
   * Without a mouse press, hovering an option of an open drop-down does not select it, does not run
   * the selection callback, and does not close the list.
   */
  @Test
  void noClickDoesNotSelectOptionOrCallOnSelect() {
    placeOptionUnderMouse(2);
    view.setOpen(true);

    controller.handleInput();

    assertEquals(0, view.getSelected());
    assertTrue(selections.isEmpty());
    assertTrue(view.isOpen());
  }
}

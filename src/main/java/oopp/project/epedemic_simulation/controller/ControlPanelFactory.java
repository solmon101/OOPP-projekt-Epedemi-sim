package oopp.project.epedemic_simulation.controller;

import java.util.List;
import oopp.project.epedemic_simulation.model.AllSymptom;
import oopp.project.epedemic_simulation.model.Infection;
import oopp.project.epedemic_simulation.model.SimulationClock;
import oopp.project.epedemic_simulation.model.SymptomSelector;
import oopp.project.epedemic_simulation.view.ButtonView;
import oopp.project.epedemic_simulation.view.ControlWindow;
import oopp.project.epedemic_simulation.view.DropDownView;

public class ControlPanelFactory {
  public static ControlSetup create(
      int width, int height, Infection infection, SimulationClock clock) {

    SymptomSelector selector = new SymptomSelector(infection);

    // Controllers: state and input
    DropDown<AllSymptom> symptoms = new DropDown<>(List.of(AllSymptom.values()), selector::select);
    /*Slider rate =
    new Slider(
        "Infection rate", 0f, 100f, infection.getInfectionRate(), infection::setInfectionRate);*/
    Button startStop = new Button(() -> clock.isRunning() ? "Pause" : "Start", clock::toggle);

    // Views: layout and drawing
    ControlWindow window =
        new ControlWindow(width, height)
            .add(new DropDownView<>(symptoms, AllSymptom::getLabel))
            //  .add(new SliderView(rate))
            .add(new ButtonView(startStop));

    ControlPanel panel = new ControlPanel(List.of(symptoms, /*rate,*/ startStop));
    return new ControlSetup(window, panel);
  }
}

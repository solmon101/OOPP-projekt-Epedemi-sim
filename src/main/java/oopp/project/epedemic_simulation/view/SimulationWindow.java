package oopp.project.epedemic_simulation.view;

import java.awt.*;
import javax.swing.*;

public class SimulationWindow extends JFrame {
  public SimulationWindow(SimulationPanel panel) {
    super("Smittsimulering");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());

    add(panel, BorderLayout.CENTER);

    pack();
    setLocationRelativeTo(null);
  }
}

package oopp.project.epedemic_simulation.view;

import java.awt.*;
import javax.swing.*;
import oopp.project.epedemic_simulation.model.ReadableRegion;
import oopp.project.epedemic_simulation.model.SimulationListener;

public class SimulationPanel extends JPanel implements SimulationListener {
  private final ReadableRegion region;
  private final PersonRenderer renderer;

  public SimulationPanel(ReadableRegion region, PersonRenderer renderer, int width, int height) {
    this.region = region;
    this.renderer = renderer;
    setPreferredSize(new Dimension(width, height));
  }

  @Override
  public void onSimulationUpdated() {
    repaint();
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2 = (Graphics2D) g;

    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    region.forEachPerson((x, y, state) -> renderer.draw(g2, x, y, state));
  }
}

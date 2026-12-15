package oopp.project.epedemic_simulation.model.person;

import oopp.project.epedemic_simulation.model.simulation.World;

public interface Activity {
  Activity update(Person person, World world);
}

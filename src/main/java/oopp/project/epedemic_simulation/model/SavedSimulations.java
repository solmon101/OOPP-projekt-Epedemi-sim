package oopp.project.epedemic_simulation.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Keeps track of the file names of the simulations that have been saved. */
public class SavedSimulations {
  private final List<String> fileNames = new ArrayList<>();

  public void add(String fileName) {
    fileNames.add(fileName);
  }

  public int getCount() {
    return fileNames.size();
  }

  /** Returns a read-only view of the saved file names, always showing the current content. */
  public List<String> getAll() {
    return Collections.unmodifiableList(fileNames);
  }
}

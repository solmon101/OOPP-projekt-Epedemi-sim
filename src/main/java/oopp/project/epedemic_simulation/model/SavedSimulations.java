package oopp.project.epedemic_simulation.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SavedSimulations {
  private final List<String> fileNames = new ArrayList<>();

  public void add(String fileName) {
    fileNames.add(fileName);
  }

  public int getCount() {
    return fileNames.size();
  }

  public List<String> getAll() {
    return Collections.unmodifiableList(fileNames);
  }
}

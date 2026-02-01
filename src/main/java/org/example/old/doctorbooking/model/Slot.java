package org.example.old.doctorbooking.model;

import java.time.LocalTime;

public class Slot {
  LocalTime start;
  LocalTime end;

  public Slot(LocalTime start, LocalTime end) {
    this.start = start;
    this.end = end;
  }

  public LocalTime getStart() {
    return start;
  }

  public void setStart(LocalTime start) {
    this.start = start;
  }

  public LocalTime getEnd() {
    return end;
  }

  public void setEnd(LocalTime end) {
    this.end = end;
  }

  @Override
  public String toString() {
    return "Slot{" +
        "start=" + start +
        ", end=" + end +
        '}';
  }
}

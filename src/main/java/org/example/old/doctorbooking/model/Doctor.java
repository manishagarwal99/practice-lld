package org.example.old.doctorbooking.model;

import org.example.old.doctorbooking.enums.Speciality;

import java.util.ArrayList;
import java.util.List;

public class Doctor{

  Integer id;
  private String name;
  private Speciality speciality;
  private ArrayList<Slot> allSlots;
  private ArrayList<Slot> availableSlots;
  private ArrayList<Slot> bookedSlots;

  public Doctor(String name, Speciality speciality) {
    this.name = name;
    this.speciality = speciality;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public List<Slot> getAllSlots() {
    return allSlots;
  }

  public void setAllSlots(ArrayList<Slot> allSlots) {
    this.allSlots = allSlots;
  }

  public Speciality getSpeciality() {
    return speciality;
  }

  public void setSpeciality(Speciality speciality) {
    this.speciality = speciality;
  }

  public ArrayList<Slot> getAvailableSlots() {
    return availableSlots;
  }

  public void setAvailableSlots(ArrayList<Slot> availableSlots) {
    this.availableSlots = availableSlots;
  }

  public ArrayList<Slot> getBookedSlots() {
    return bookedSlots;
  }

  public void setBookedSlots(ArrayList<Slot> bookedSlots) {
    this.bookedSlots = bookedSlots;
  }

  @Override
  public String toString() {
    return "Doctor{" +
        "speciality=" + speciality +
        ", availableSlots=" + availableSlots +
        ", bookedSlots=" + bookedSlots +
        ", name='" + name + '\'' +
        '}';
  }
}

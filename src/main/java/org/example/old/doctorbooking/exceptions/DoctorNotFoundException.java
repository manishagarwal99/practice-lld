package org.example.old.doctorbooking.exceptions;

public class DoctorNotFoundException extends RuntimeException {
  public DoctorNotFoundException(Integer docId) {
    super("Doctor with given Id not found: " + docId);
  }
}

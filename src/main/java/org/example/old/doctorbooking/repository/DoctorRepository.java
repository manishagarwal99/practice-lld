package org.example.old.doctorbooking.repository;

import org.example.old.doctorbooking.enums.Speciality;
import org.example.old.doctorbooking.exceptions.DoctorNotFoundException;
import org.example.old.doctorbooking.model.Doctor;
import org.example.old.doctorbooking.model.Slot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DoctorRepository {

  Integer id = 1000;
  HashMap<Integer, Doctor> doctorsMap = new HashMap<>();


  public void saveSlot(Integer docId, Doctor doctor, Slot slot) {
      ArrayList<Slot> availableSlots = doctor.getAvailableSlots() != null ? doctor.getAvailableSlots() : new ArrayList<>();
      availableSlots.add(slot);
      doctor.setAvailableSlots(availableSlots);
      doctorsMap.put(docId, doctor);
  }

  public List<Slot> getExistingSlots(Doctor curios) {
    return curios.getAllSlots()==null ? List.of() : curios.getAllSlots();
  }

  public List<Doctor> getDoctorsSpeciality(Speciality speciality) {
    List<Doctor> doctorBySpeciality = new ArrayList<>();
    doctorsMap.forEach((i, doc) -> {
      if (doc.getSpeciality().equals(speciality)) {
        doctorBySpeciality.add(doc);
      }
    });
    return doctorBySpeciality;
  }

  public void clearAll() {
    doctorsMap.clear();
  }

  public Doctor getDoctorWithId(Integer docId) {
    Doctor doctor = doctorsMap.get(docId);
    if (doctor != null) {
      return doctor;
    }
    else{
      throw new DoctorNotFoundException(docId);
    }
  }
}

package org.example.old.doctorbooking.service;

import org.example.old.doctorbooking.exceptions.SlotException;
import org.example.old.doctorbooking.enums.Speciality;
import org.example.old.doctorbooking.model.Doctor;
import org.example.old.doctorbooking.model.Slot;
import org.example.old.doctorbooking.repository.DoctorRepository;

import java.time.Duration;
import java.util.List;

public class DoctorService {
  DoctorRepository doctorRepository;

  public DoctorService(DoctorRepository doctorRepository) {
    this.doctorRepository = doctorRepository;
  }

  public void registerAvailability(Integer docId, Slot slot) {
    Doctor doctorWithId = doctorRepository.getDoctorWithId(docId);
    checkSlotValidity(doctorWithId, slot);
//    doctorRepository.saveSlot(doctorWithId, slot);
  }

  private void checkSlotValidity(Doctor curios, Slot slot) {
    if (Duration.between(slot.getEnd(), slot.getStart()).equals(Duration.ofMinutes(30))){
      throw new SlotException("Slot duration to be 30 minutes.");
    } else if (slot.getStart().isAfter(slot.getEnd())) {
      throw new SlotException("Slot start time should be before end time.");
    }

    List<Slot> existingSlots = doctorRepository.getExistingSlots(curios);
    existingSlots.forEach(existingSlot -> {
      if ((slot.getStart().isAfter(existingSlot.getStart()) && slot.getStart().isBefore(existingSlot.getEnd())) ||
          (slot.getEnd().isAfter(existingSlot.getStart()) && slot.getEnd().isBefore(existingSlot.getEnd())) || slot.getEnd().equals(existingSlot.getEnd())){
          throw new SlotException("Overlapping or equal slot timings not allowed");
      }
    });
  }

  public void showAvailabilityBySpeciality(Speciality speciality) {
    List<Doctor> doctorsSpeciality = doctorRepository.getDoctorsSpeciality(speciality);
    doctorsSpeciality.forEach(this::printDoctorsAvailability);
  }

  private void printDoctorsAvailability(Doctor doctor) {
    System.out.println("Name: "+ doctor.getName());
    if(doctor.getAvailableSlots().isEmpty()){
      System.out.println("No slots available!");
    }
    else
    {
      System.out.println("Availability: ");
      doctor.getAvailableSlots().forEach(a -> System.out.println(a.getStart() + " " + a.getEnd()));
    }
  }

  public void clearDoctorRegistry() {
    doctorRepository.clearAll();
  }

//  public Doctor createDoctor(String name, Speciality speciality) {
////    Doctor doctor = doctorRepository.saveNewDoctor(name, speciality);
////    System.out.println("Welcome Dr. "+doctor.getName()+"!");
////    return doctor;
//  }
}

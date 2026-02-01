package org.example.old.doctorbooking;

import org.example.old.doctorbooking.enums.Speciality;
import org.example.old.doctorbooking.repository.DoctorRepository;
import org.example.old.doctorbooking.service.DoctorService;

public class Driver {
  public static void main(String[] args) {

    System.out.println("Hello world!");

    DoctorRepository doctorRepository = new DoctorRepository();
    DoctorService doctorService = new DoctorService(doctorRepository);

//    use predefined objects now. change them to accept data from cmd later
//    Doctor curios = doctorService.createDoctor("Curios", Speciality.CARDIOLOGIST);
//    Slot curiosSlot1 = new Slot(LocalTime.of(9,30), LocalTime.of(10,0));
//    doctorService.registerAvailability(curios, curiosSlot1);
//    Slot curiosSlot2 = new Slot(LocalTime.of(9,30), LocalTime.of(10,0));
//    doctorService.registerAvailability(curios, curiosSlot2);
//    Slot curiosSlot3 = new Slot(LocalTime.of(9,30), LocalTime.of(10,0));
//    doctorService.registerAvailability(curios, curiosSlot3);

//    Doctor dreadful = doctorService.createDoctor("Dreadful", Speciality.CARDIOLOGIST);
//    Slot dreadfulSlot1 = new Slot(LocalTime.of(9,30), LocalTime.of(10,0));
//    doctorService.registerAvailability(dreadful, dreadfulSlot1);
//    Slot dreadfulSlot2 = new Slot(LocalTime.of(9,30), LocalTime.of(10,0));
//    doctorService.registerAvailability(dreadful, dreadfulSlot2);
//    Slot dreadfulSlot3 = new Slot(LocalTime.of(9,30), LocalTime.of(10,0));
//    doctorService.registerAvailability(dreadful, dreadfulSlot3);

    doctorService.showAvailabilityBySpeciality(Speciality.CARDIOLOGIST);

//    System.out.println(curios);

    doctorService.clearDoctorRegistry();
  }
}
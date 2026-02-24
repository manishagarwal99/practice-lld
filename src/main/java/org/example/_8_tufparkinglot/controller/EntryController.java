package org.example._8_tufparkinglot.controller;

import org.example._8_tufparkinglot.domain.ParkingSlot;
import org.example._8_tufparkinglot.domain.Ticket;
import org.example._8_tufparkinglot.domain.Vehicle;
import org.example._8_tufparkinglot.service.SlotService;
import org.example._8_tufparkinglot.service.TicketService;

import java.util.Optional;
import java.util.UUID;

public class EntryController {
  private final TicketService ticketService;
  private final SlotService slotService;

  public EntryController(TicketService ticketService, SlotService slotService) {
    this.ticketService = ticketService;
    this.slotService = slotService;
    System.out.println("[CONTROLLER] EntryController initialized");
  }

  public EntryResult enterVehicle(String licensePlate, Vehicle.VehicleType vehicleType) {
    System.out.println("[CONTROLLER] Vehicle entry request - License: " + licensePlate + ", Type: " + vehicleType);

    try {
      // Create vehicle
      Vehicle vehicle = new Vehicle(licensePlate, vehicleType);
      System.out.println("[CONTROLLER] Vehicle created: " + vehicle.getId());
//      ParkingSlot slot = strategy.findSlot(floors, vehicle);
//      if (slot == null) {
//        throw new RuntimeException("Parking Full for type: " + vehicle.getVehicleType());
//      }
      // Allocate slot
      Optional<UUID> slotId = slotService.allocateSlot(vehicleType)
          .map(ParkingSlot::getId);

      if (slotId.isEmpty()) {
        return new EntryResult(false, null, null, "No available slots for vehicle type: " + vehicleType);
      }

      // Generate ticket
      Ticket ticket = ticketService.generateTicket(vehicle, slotId.get());

      System.out.println("[CONTROLLER] Vehicle entry successful - Ticket: " + ticket.getId() + ", Slot: " + slotId.get());
      return new EntryResult(true, ticket.getId(), slotId.get(), "Entry successful");

    } catch (Exception e) {
      System.out.println("[CONTROLLER] Vehicle entry failed: " + e.getMessage());
      return new EntryResult(false, null, null, e.getMessage());
    }
  }

  public record EntryResult(boolean success, UUID ticketId, UUID slotId, String message) {
  }
}
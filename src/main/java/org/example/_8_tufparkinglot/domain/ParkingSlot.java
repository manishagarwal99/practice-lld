package org.example._8_tufparkinglot.domain;

import java.util.UUID;

public class ParkingSlot {
  private final UUID id;
  private final Vehicle.VehicleType slotType;
  private boolean isOccupied;
  private final int floorNumber;
//  private final List<Vehicle> parkedBikes = new ArrayList<>(); // For 4-bike rule

  public ParkingSlot(Vehicle.VehicleType slotType, int floorNumber) {
    this.id = UUID.randomUUID();
    this.slotType = slotType;
    this.isOccupied = false;
    this.floorNumber = floorNumber;
  }

//  public boolean canAddBike() {
//    // Can add bike if it's a CAR spot with < 4 bikes and no actual car
//    return slotType == Vehicle.VehicleType.CAR && !isOccupied && parkedBikes.size() < 4;
//  }
//
//  public void parkVehicle(Vehicle v) {
//    if (v.getVehicleType() == Vehicle.VehicleType.BIKE && slotType == Vehicle.VehicleType.CAR) {
//      parkedBikes.add(v);
//    } else {
//      this.isOccupied = true;
//    }
//  }

  // Getters and Setters
  public UUID getId() {
    return id;
  }

  public Vehicle.VehicleType getSlotType() {
    return slotType;
  }

  public boolean isOccupied() {
    return isOccupied;
  }

  public void setOccupied(boolean occupied) {
    isOccupied = occupied;
  }

  public int getFloorNumber() {
    return floorNumber;
  }

  @Override
  public String toString() {
    return "ParkingSlot{" +
        "id=" + id +
        ", slotType=" + slotType +
        ", isOccupied=" + isOccupied +
        ", floorNumber=" + floorNumber +
        '}';
  }
}
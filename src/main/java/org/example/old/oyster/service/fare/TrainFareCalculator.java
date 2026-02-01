package org.example.old.oyster.service.fare;

public class TrainFareCalculator implements FareCalculator {
  @Override
  public double calculateFare(String source, String destination) {
    // Logic to calculate fare based on source and destination
    return getTrainFare(source, destination);
  }

  private double getTrainFare(String source, String destination) {
    // Sample fare calculation (Assume different fares for different routes)
    return Math.random() * 100; // Replace with actual logic
  }
}


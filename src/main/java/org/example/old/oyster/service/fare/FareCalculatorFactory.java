package org.example.old.oyster.service.fare;

public class FareCalculatorFactory {
  public static FareCalculator getFareCalculator(String transportType) {
    if ("TRAIN".equalsIgnoreCase(transportType)) {
      return new TrainFareCalculator();
    } else if ("BUS".equalsIgnoreCase(transportType)) {
      return new BusFareCalculator();
    }
    throw new IllegalArgumentException("Invalid transport type: " + transportType);
  }
}

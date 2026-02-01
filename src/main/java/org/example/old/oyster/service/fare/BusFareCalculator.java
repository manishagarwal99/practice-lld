package org.example.old.oyster.service.fare;

public class BusFareCalculator implements FareCalculator {
  private static final double FIXED_FARE = 1.80;

  @Override
  public double calculateFare(String source, String destination) {
    return FIXED_FARE;
  }
}


package org.example.old.oyster.model;

import org.example.old.oyster.enums.TransportType;

public class BusStation extends Station {

  public BusStation(String name) {
    super(TransportType.BUS, name);
  }
}

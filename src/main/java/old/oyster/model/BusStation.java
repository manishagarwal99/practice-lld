package old.oyster.model;

import old.oyster.enums.TransportType;

public class BusStation extends Station {

  public BusStation(String name) {
    super(TransportType.BUS, name);
  }
}

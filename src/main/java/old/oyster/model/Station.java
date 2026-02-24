package old.oyster.model;

import old.oyster.enums.TransportType;

public class Station {
  private String name;
  private TransportType type;

  public Station(TransportType type, String name) {
    this.type = type;
    this.name = name;
  }
}

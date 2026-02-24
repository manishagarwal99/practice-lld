package old.oyster.model;

import old.oyster.enums.TransportType;

import java.util.List;

public class TrainStation extends Station {

  private final List<Integer> zones;

  public TrainStation(String name, List<Integer> zones) {
    super(TransportType.TUBE, name);
    this.zones = zones;
  }

  public List<Integer> getZones() {
    return zones;
  }
}

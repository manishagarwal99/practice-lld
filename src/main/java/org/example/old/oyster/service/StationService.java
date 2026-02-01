package org.example.old.oyster.service;

import org.example.old.oyster.enums.TransportType;
import org.example.old.oyster.enums.UserAction;
import org.example.old.oyster.model.BusStation;
import org.example.old.oyster.model.OysterCard;
import org.example.old.oyster.model.TrainStation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StationService {

  private final Map<String, TrainStation> tubeStationNameToZoneMap = new HashMap<>();
  private final Map<String, BusStation> busStationNameToZoneMap = new HashMap<>();

  public void addTubeStation(String stationName, int zone) {
    TrainStation station = tubeStationNameToZoneMap.get(stationName);
    if (station == null) {
      tubeStationNameToZoneMap.put(stationName, new TrainStation(stationName, List.of(zone)));
    } else {
      station.getZones().add(zone);
    }
  }

  public void addBusStation(String stationName) {
    busStationNameToZoneMap.put(stationName, new BusStation(stationName));
  }


  public void process(UserAction action, OysterCard card, TransportType stationType, String station) {
//    if (action == UserAction.SWIPE_IN) {
//      swipeIn(card, stationType, station);
//    }
//    else{
//      swipeOut(card, stationType, station);
//    }
  }

  private void swipeIn(OysterCard card, TransportType stationType, String station) {
    if (stationType.equals(TransportType.BUS)) {
      
    }
    else {
      UserAction lastAction = card.getLastAction();
      if (lastAction == UserAction.SWIPE_IN) {
//        card.setBalance();
      }
    }
  }
}

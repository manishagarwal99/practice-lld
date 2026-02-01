package org.example.old.oyster;

import org.example.old.oyster.enums.TransportType;
import org.example.old.oyster.enums.UserAction;
import org.example.old.oyster.model.OysterCard;
import org.example.old.oyster.model.User;
import org.example.old.oyster.service.CardService;
import org.example.old.oyster.service.StationService;

public class Main {

  public static void main(String[] args) {

    OysterCard oysterCard = new OysterCard(1, 0.0);
    User user = new User("1", "john doe", oysterCard);

    CardService cardService = new CardService();
    cardService.loadCard(user.getCard(), 30);

    StationService stationService = new StationService();
    stationService.addTubeStation("Holborn", 1);
    stationService.addTubeStation("Aldgate", 1);
    stationService.addTubeStation("Earl’s Court", 1);
    stationService.addTubeStation("Earl’s Court", 2);
    stationService.addTubeStation("Hammersmith", 2);
    stationService.addTubeStation("Arsenal", 2);
    stationService.addTubeStation("Wimbledon", 3);
    stationService.addBusStation("Earl’s Court");

    stationService.process(UserAction.SWIPE_IN, oysterCard, TransportType.TUBE, "Holborn");
    stationService.process(UserAction.SWIPE_OUT,oysterCard, TransportType.TUBE, "Earl’s Court");

    stationService.process(UserAction.SWIPE_IN,oysterCard, TransportType.BUS, "Earl’s Court");
    stationService.process(UserAction.SWIPE_OUT, oysterCard, TransportType.BUS, "Chelsea");

    stationService.process(UserAction.SWIPE_IN,oysterCard, TransportType.TUBE, "Earl’s Court");
    stationService.process(UserAction.SWIPE_OUT, oysterCard, TransportType.TUBE, "Hammersmith");


  }
}

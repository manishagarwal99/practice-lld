package org.example.old.hotelbooking.model;

import org.example.old.hotelbooking.model.rooms.Room;

import java.util.Map;

public class Hotel {

  private String name;
  private Map<String, Room> roomMap;
  private Map<Integer, Reservation> reservationMap;

  void mm(){

    roomMap.get("1-3");
  }

}

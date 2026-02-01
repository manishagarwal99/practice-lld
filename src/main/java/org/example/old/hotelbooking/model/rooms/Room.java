package org.example.old.hotelbooking.model.rooms;

import org.example.old.hotelbooking.enums.RoomType;

import java.util.UUID;

public abstract class Room {

  private String id;
  private boolean isAvailable;
  private RoomType type;
  private double cost;

  protected Room(RoomType type, double cost) {
    this.id = UUID.randomUUID().toString();
    this.type= type;
    this.isAvailable=true;
    this.cost = cost;
  }

}

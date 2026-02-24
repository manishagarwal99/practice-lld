package old.hotelbooking.model;

import old.hotelbooking.model.rooms.Room;

import java.time.LocalDate;

public class Reservation {
  private Integer id;
  private Guest guest;
  private Room room;
  private LocalDate date;
  private Payment payment;
}

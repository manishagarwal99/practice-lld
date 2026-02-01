package org.example.old.oyster.model;

public class User {

  private final String id;
  private final String name;
  private OysterCard card;

  public User(String id, String name, OysterCard card) {
    this.id = id;
    this.name = name;
    this.card = card;
  }

  public String getName() {
    return name;
  }

  public OysterCard getCard() {
    return card;
  }
}

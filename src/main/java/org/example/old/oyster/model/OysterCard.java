package org.example.old.oyster.model;

import org.example.old.oyster.enums.UserAction;

public class OysterCard {
  private int cardNumber;
  private double balance;
  private UserAction lastAction;

  public OysterCard(int cardNumber, double balance) {
    this.cardNumber = cardNumber;
    this.balance = balance;
  }

  public double getBalance() {
    return balance;
  }

  public void setBalance(double balance) {
    this.balance = balance;
  }

  public UserAction getLastAction() {
    return lastAction;
  }

  public void setLastAction(UserAction lastAction) {
    this.lastAction = lastAction;
  }
}

package org.example.old.splitwise.model;

import java.util.HashMap;
import java.util.Map;

public class User {

  private final String id;
  private final String name;
  private final String email;
  private final String mobileNumber;
  private Map<User, Double> owes;
  private Map<User, Double> borrows;

  public void setBorrows(Map<User, Double> borrows) {
    this.borrows = borrows;
  }

  public void setOwes(Map<User, Double> owes) {
    this.owes = owes;
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getEmail() {
    return email;
  }

  public String getMobileNumber() {
    return mobileNumber;
  }

  public Map<User, Double> getOwes() {
    return owes;
  }

  public Map<User, Double> getBorrows() {
    return borrows;
  }

  public User(String id, String name, String email, String mobileNumber) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.mobileNumber = mobileNumber;
    this.owes = new HashMap<>();
    this.borrows = new HashMap<>();
  }
}

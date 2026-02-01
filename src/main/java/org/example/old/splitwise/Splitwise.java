package org.example.old.splitwise;

import org.example.old.splitwise.model.User;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class Splitwise {

  Map<String, User> userMap;
  Map<String, Map<String, Double>> balanceSheet;

  public void addUsers(User... users) {
    Arrays.stream(users).forEach(user -> {
      userMap.put(user.getId(), user);
      balanceSheet.put(user.getId(), new HashMap<>());
    });

  }

//  public void noteExpense(User lender, int numOfUsers, SplitType splitType, List<Double> values) {
//    String.format("%.2f", 12.345);
//
//  }
}

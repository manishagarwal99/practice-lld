package org.example.old.splitwise;

import org.example.old.splitwise.model.User;

public class Main {

  public static void main(String[] args) {

    User user1 = new User("1", "u1", "email1", "123455");
    User user2 = new User("2", "u2", "email2", "123456");
    User user3 = new User("3", "u3", "email3", "123457");
    User user4 = new User("4", "u4", "email4", "123458");

    Splitwise splitwise = new Splitwise();
    splitwise.addUsers(user1, user2, user3, user4);

//    splitwise.noteExpense("EXPENSE <user-id-of-person-who-paid> " +
//        "<no-of-users> " +
//        "<space-separated-list-of-users> " +
//        "<EQUAL/EXACT/PERCENT> " +
//        "<space-separated-values-in-case-of-non-equal>");
//
//    splitwise.showBalance();
//    splitwise.showBalance(user1);
  }
}

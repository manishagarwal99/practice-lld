package org.example.old.oyster.service;

import org.example.old.oyster.model.OysterCard;

import java.util.logging.Logger;

public class CardService {

  private static final Logger logger = Logger.getLogger(CardService.class.getName());

  public void loadCard(OysterCard card, double amount) {
    card.setBalance(amount);
  }

  public void viewBalance(OysterCard card) {
    logger.info("Available Balance is $"+card.getBalance());
  }


}

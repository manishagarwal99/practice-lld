package _9_vendingmachine.state;

import _9_vendingmachine.Coin;
import _9_vendingmachine.Note;
import _9_vendingmachine.Product;

public interface VendingMachineState {
  void selectProduct(Product product);

  void insertCoin(Coin coin);

  void insertNote(Note note);

  void dispenseProduct();

  void returnChange();
}

package org.example._9_vendingmachine;

import org.example._9_vendingmachine.state.DispenseState;
import org.example._9_vendingmachine.state.IdleState;
import org.example._9_vendingmachine.state.ReadyState;
import org.example._9_vendingmachine.state.ReturnChangeState;
import org.example._9_vendingmachine.state.VendingMachineState;

public class VendingMachine {

  private static VendingMachine instance;
  public Inventory inventory;
  private VendingMachineState currentState;
  private Product selectedProduct;
  private double totalPayment;

  private VendingMachine() {
    inventory = new Inventory();
    currentState = new IdleState(this);
    selectedProduct = null;
    totalPayment = 0.0;
  }

  public static synchronized VendingMachine getInstance() {
    if (instance == null) {
      instance = new VendingMachine();
    }
    return instance;
  }

  public void setState(VendingMachineState state) {
    currentState = state;
  }

  public void selectProduct(Product product) {
    currentState.selectProduct(product);
  }

  public void insertCoin(Coin coin) {
    currentState.insertCoin(coin);
  }

  public void insertNote(Note note) {
    currentState.insertNote(note);
  }

  public void dispenseProduct() {
    currentState.dispenseProduct();
  }

  public void returnChange() {
    currentState.returnChange();
  }


  public VendingMachineState getIdleState() {
    return idleState;
  }

  public VendingMachineState getReadyState() {
    return readyState;
  }

  public VendingMachineState getDispenseState() {
    return dispenseState;
  }

  public VendingMachineState getReturnChangeState() {
    return returnChangeState;
  }

  public Product getSelectedProduct() {
    return selectedProduct;
  }

  public void setSelectedProduct(Product product) {
    selectedProduct = product;
  }

  public void resetSelectedProduct() {
    selectedProduct = null;
  }

  public double getTotalPayment() {
    return totalPayment;
  }

  public void addCoin(Coin coin) {
    totalPayment += coin.getValue();
  }

  public void addNote(Note note) {
    totalPayment += note.getValue();
  }

  public void resetPayment() {
    totalPayment = 0.0;
  }
}

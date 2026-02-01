package org.example.multithreading;

public class PrintOddEvenUsingSynchronizedBlock {
  private static final int MAX = 10; // Print numbers till 10
  private int number = 1;
  private final Object lock = new Object();

  public static void main(String[] args) {
    PrintOddEvenUsingSynchronizedBlock printer = new PrintOddEvenUsingSynchronizedBlock();

    Thread oddThread = new Thread(() -> printer.printOdd(), "Odd-Thread");
    Thread evenThread = new Thread(() -> printer.printEven(), "Even-Thread");

    oddThread.start();
    evenThread.start();
  }

  private void printOdd() {
    while (number <= MAX) {
      synchronized (lock) {
        if (number % 2 == 1) {
          System.out.println(Thread.currentThread().getName() + ": " + number);
          number++;
          lock.notify(); // Wake up even thread
        } else {
          try {
            lock.wait(); // Wait for even thread
          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
          }
        }
      }
    }
  }

  private void printEven() {
    while (number <= MAX) {
      synchronized (lock) {
        if (number % 2 == 0) {
          System.out.println(Thread.currentThread().getName() + ": " + number);
          number++;
          lock.notify(); // Wake up odd thread
        } else {
          try {
            lock.wait(); // Wait for odd thread
          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
          }
        }
      }
    }
  }
}

package org.example.multithreading;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class PrintOddEvenUsingLock {
  private static final int MAX = 10;
  private int number = 1;
  private final Lock lock = new ReentrantLock();
  private final Condition oddTurn = lock.newCondition();
  private final Condition evenTurn = lock.newCondition();

//  public static void main(String[] args) {
//    PrintOddEvenUsingLock printer = new PrintOddEvenUsingLock();
//
//    Thread oddThread = new Thread(() -> printer.printOdd(), "Odd-Thread");
//    Thread evenThread = new Thread(() -> printer.printEven(), "Even-Thread");
//
//    oddThread.start();
//    evenThread.start();
//  }

  public static void main(String[] args) {
    PrintOddEvenUsingLock printer = new PrintOddEvenUsingLock();

    Thread ot = new Thread(printer::printOdd, "Odd thread");
    Thread et = new Thread(printer::printEven, "Even thread");

    ot.start();
    et.start();
  }

  private void printOdd() {
    while (number <= MAX) {
      lock.lock();
      try {
        while (number % 2 == 0) {
          oddTurn.await(); // Wait until it's odd
        }
        System.out.println(Thread.currentThread().getName() + ": " + number);
        number++;
        evenTurn.signal(); // Wake up even thread
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      } finally {
        lock.unlock();
      }
    }
  }

  private void printEven() {
    while (number <= MAX) {
      lock.lock();
      try {
        while (number % 2 == 1) {
          evenTurn.await(); // Wait until it's even
        }
        System.out.println(Thread.currentThread().getName() + ": " + number);
        number++;
        oddTurn.signal(); // Wake up odd thread
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      } finally {
        lock.unlock();
      }
    }
  }
}

//APPr 2
class OddEvenPrinter {

  private int number = 1;
  private final int MAX = 10;   // print 1 to 10

  public static void main(String[] args) {
    OddEvenPrinter printer = new OddEvenPrinter();

    Thread oddThread = new Thread(() -> printer.printOdd());
    Thread evenThread = new Thread(() -> printer.printEven());

    oddThread.start();
    evenThread.start();
  }

  public synchronized void printOdd() {
    while (number < MAX) {
      while (number % 2 == 0) {  // if even, wait
        try { wait(); } catch (Exception ignored) {}
      }

      System.out.println("Odd: " + number);
      number++;
      notify();  // wake up even thread
    }
  }

  public synchronized void printEven() {
    while (number <= MAX) {
      while (number % 2 == 1) {  // if odd, wait
        try { wait(); } catch (Exception ignored) {}
      }

      System.out.println("Even: " + number);
      number++;
      notify();  // wake up odd thread
    }
  }
}


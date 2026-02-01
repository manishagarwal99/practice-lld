package org.example.multithreading;

import java.util.concurrent.atomic.AtomicInteger;

public class AtomicIncrementTo1000 {

  AtomicInteger atomicInteger = new AtomicInteger(0);

  public void increment() {
    while (true) {
      atomicInteger.getAndIncrement();
      if (atomicInteger.get() >= 1000) {
        break;
      }
    }
  }

  public static void main(String[] args) {
    AtomicIncrementTo1000 incrementer = new AtomicIncrementTo1000();
    Thread t1 = new Thread(incrementer::increment ,"t1");
    Thread t2 = new Thread(incrementer::increment, "t2");

    t1.start();
    t2.start();

    try {
      t1.join();
      t2.join();
      System.out.println("Countssssser: " + incrementer.atomicInteger.get());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}

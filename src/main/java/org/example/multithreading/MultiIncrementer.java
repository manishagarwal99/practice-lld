package org.example.multithreading;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class MultiIncrementer {
  private static final int TARGET = 5000;




  public static void main(String[] args) {
    MultiIncrementer incrementer = new MultiIncrementer();

    System.out.println("Incrementing using Lock:");
    incrementer.incrementWithLock();

    System.out.println("\nIncrementing using AtomicInteger:");
    incrementer.incrementWithAtomicInteger();

    System.out.println("\nIncrementing using Synchronized:");
    incrementer.incrementWithSynchronized();
  }

  // 1️⃣ Method using Lock
  private final Lock lock = new ReentrantLock();
  private int counterLock = 0;
  public void incrementWithLock() {
    Runnable task = () -> {
      while (true) {
        lock.lock();
        try {
          if (counterLock >= TARGET) {
            break;
          }
          counterLock++;
          System.out.println(Thread.currentThread().getName() + " -> Counter: " + counterLock);
        } finally {
          lock.unlock();
        }
      }
    };

    Thread t1 = new Thread(task, "Lock-Thread-1");
    Thread t2 = new Thread(task, "Lock-Thread-2");

    t1.start();
    t2.start();

    waitForThreads(t1, t2);
  }

  // 2️⃣ Method using AtomicInteger
  private final AtomicInteger atomicCounter = new AtomicInteger(0);

  public void incrementWithAtomicInteger() {
    Runnable task = () -> {
      while (true) {
        int current = atomicCounter.getAndIncrement();
        if (current >= TARGET) {
          break;
        }
        System.out.println(Thread.currentThread().getName() + " -> Counter: " + (current + 1));
      }
    };

    Thread t1 = new Thread(task, "Atomic-Thread-1");
    Thread t2 = new Thread(task, "Atomic-Thread-2");

    t1.start();
    t2.start();

    waitForThreads(t1, t2);
  }

  // 3️⃣ Method using synchronized block
  private int counterSync = 0;

  public void incrementWithSynchronized() {
    Runnable task = () -> {
      while (true) {
        synchronized (this) {
          if (counterSync >= TARGET) {
            break;
          }
          counterSync++;
          System.out.println(Thread.currentThread().getName() + " -> Counter: " + counterSync);
        }
      }
    };

    Thread t1 = new Thread(task, "Sync-Thread-1");
    Thread t2 = new Thread(task, "Sync-Thread-2");

    t1.start();
    t2.start();

    waitForThreads(t1, t2);
  }

  // 🔥 Helper method to wait for both threads to finish
  private void waitForThreads(Thread t1, Thread t2) {
    try {
      t1.join();
      t2.join();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
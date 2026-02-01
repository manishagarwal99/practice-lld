package org.example.multithreading;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class LockIncrementTo1000 {

    Lock lock = new ReentrantLock();
    private static int counter = 0;

    public static void main(String[] args) {
        LockIncrementTo1000 incrementer = new LockIncrementTo1000();
        Thread t1 = new Thread(incrementer::increment, "t1");
        Thread t2 = new Thread(incrementer::increment, "t2");

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
            System.out.println("Countess: " + counter);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void increment() {
        while (true) {
            lock.lock();
            //we put lock inside while loop to make sure that both the threads can get to it instead of one thread
            // acquiring the lock and printing all the values from 0 to 1000.
            try {
                if (counter >= 1000) {
                    break;
                }
                counter++;
                System.out.println("Counter: " + counter);
            } finally {
                lock.unlock();
            }
        }
    }
}

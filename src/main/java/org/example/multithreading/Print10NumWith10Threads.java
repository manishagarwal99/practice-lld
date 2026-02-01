package org.example.multithreading;

import java.util.concurrent.atomic.AtomicInteger;

public class Print10NumWith10Threads {

    public class OrderedThreadsWaitNotify {
        private static final Object lock = new Object();
        private static int current = 1;

        public static void main(String[] args) {
            for (int i = 1; i <= 10; i++) {
                int threadNum = i;
                new Thread(() -> printNumber(threadNum)).start();
            }
        }
        private static void printNumber(int threadNum) {
            synchronized (lock) {
                while (threadNum != current) {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                System.out.println(threadNum);
                current++;
                lock.notifyAll();
            }
        }
    }

    public static void main(String[] args) {
        int k = 5; // You can set k to any value <= 10
        AtomicInteger counter = new AtomicInteger(1);
        Runnable task = () -> {
            while (true) {
                int num = counter.getAndIncrement();
                if (num > 10) break;
                System.out.println(num);
            }
        };
        for (int i = 0; i < k; i++) {
            new Thread(task).start();
        }
    }

}

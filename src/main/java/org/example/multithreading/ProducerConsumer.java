package org.example.multithreading;

import java.util.*;

class ProducerConsumer {
    private final Queue<Integer> q = new LinkedList<>();
    private final int CAPACITY = 5;

    public synchronized void produce(int x) throws InterruptedException {
        while (q.size() == CAPACITY) wait();
        q.add(x);
        notifyAll();
    }

    public synchronized int consume() throws InterruptedException {
        while (q.isEmpty()) wait();
        int x = q.poll();
        notifyAll();
        return x;
    }

    public static void main(String[] args) {
        ProducerConsumer pc = new ProducerConsumer();

        Runnable producer = () -> {
            try {
                for (int i = 0; i < 10; i++) {
                    pc.produce(i);
                    System.out.println("Produced " + i);
                }
            } catch (InterruptedException ignored) {}
        };

        Runnable consumer = () -> {
            try {
                for (int i = 0; i < 10; i++) {
                    System.out.println("Consumed " + pc.consume());
                }
            } catch (InterruptedException ignored) {}
        };

        new Thread(producer).start();
        new Thread(consumer).start();
    }
}


/**
 * Using Blocking Queue:
 * No explicit locks
 * No wait/notify bugs
 *
 * “For learning and low-level understanding, I use synchronized with wait/notify.
 * In production, I prefer BlockingQueue because it’s simpler and safer.”
 */

//class ProducerConsumer {
//    public static void main(String[] args) {
//        BlockingQueue<Integer> q = new ArrayBlockingQueue<>(5);
//
//        Runnable producer = () -> {
//            try {
//                for (int i = 0; i < 10; i++) {
//                    q.put(i);
//                    System.out.println("Produced " + i);
//                }
//            } catch (InterruptedException ignored) {}
//        };
//
//        Runnable consumer = () -> {
//            try {
//                for (int i = 0; i < 10; i++) {
//                    System.out.println("Consumed " + q.take());
//                }
//            } catch (InterruptedException ignored) {}
//        };
//
//        new Thread(producer).start();
//        new Thread(consumer).start();
//    }
//}
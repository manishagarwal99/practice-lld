package org.example.multithreading;

public class DeadlockDemo {

    private static final Object LOCK_1 = new Object();
    private static final Object LOCK_2 = new Object();

    public static void main(String[] args) {

        Thread t1 = new Thread(() -> {
            synchronized (LOCK_1) {
                System.out.println("Thread 1 acquired LOCK_1");

                try { Thread.sleep(100); } catch (InterruptedException ignored) {}

                synchronized (LOCK_2) {
                    System.out.println("Thread 1 acquired LOCK_2");
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (LOCK_2) {
                System.out.println("Thread 2 acquired LOCK_2");

                try { Thread.sleep(100); } catch (InterruptedException ignored) {}

                synchronized (LOCK_1) {
                    System.out.println("Thread 2 acquired LOCK_1");
                }
            }
        });

        t1.start();
        t2.start();
    }


    /**
     * With reentrant lock
     */
//    private static final Lock LOCK_1 = new ReentrantLock();
//    private static final Lock LOCK_2 = new ReentrantLock();
//
//    public static void main(String[] args) {
//
//        Thread t1 = new Thread(() -> {
//            LOCK_1.lock();
//            System.out.println("Thread 1 acquired LOCK_1");
//
//            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
//
//            LOCK_2.lock();
//            System.out.println("Thread 1 acquired LOCK_2");
//
//            LOCK_2.unlock();
//            LOCK_1.unlock();
//        });
//
//        Thread t2 = new Thread(() -> {
//            LOCK_2.lock();
//            System.out.println("Thread 2 acquired LOCK_2");
//
//            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
//
//            LOCK_1.lock();
//            System.out.println("Thread 2 acquired LOCK_1");
//
//            LOCK_1.unlock();
//            LOCK_2.unlock();
//        });
//
//        t1.start();
//        t2.start();
//    }

    /**
     * To avoid deadlock:
     * Always acquire locks in the same order everywhere
     * This eliminates circular wait, which is one of the 4 deadlock conditions.
     */

//    private static final Object LOCK_1 = new Object();
//    private static final Object LOCK_2 = new Object();
//
//    public static void main(String[] args) {
//
//        Runnable task = () -> {
//            synchronized (LOCK_1) {
//                System.out.println(Thread.currentThread().getName() + " acquired LOCK_1");
//
//                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
//
//                synchronized (LOCK_2) {
//                    System.out.println(Thread.currentThread().getName() + " acquired LOCK_2");
//                }
//            }
//        };
//
//        new Thread(task, "Thread-1").start();
//        new Thread(task, "Thread-2").start();
//    }
}

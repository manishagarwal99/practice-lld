package org.example._5_taskscheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Executors {

    private final PriorityBlockingQueue<ScheduledTask> taskQueue = new PriorityBlockingQueue<>();
    private final AtomicBoolean isRunning = new AtomicBoolean(true);
    private final List<WorkerThread> workerThreads = new ArrayList<>();
    private final SchedulerContext context;
    private int threadCount;

    public Executors(int threadCount) {
        this.threadCount = threadCount;
        this.context = new SchedulerContext(taskQueue, isRunning);
        startWorkers(threadCount);
    }

    private void startWorkers(int count) {
        for (int i = 0; i < count; i++) {
            WorkerThread workerThread = new WorkerThread(context);
            workerThreads.add(workerThread);
            Thread thread = new Thread(workerThread, "Scheduler-WorkerThread-" + i);
            thread.start();
        }
    }

    // Public APIs
    public void schedule(Runnable task, long delay, TimeUnit unit) {
        long triggerTime = System.currentTimeMillis() + unit.toMillis(delay);
        taskQueue.add(new ScheduledTask(task, triggerTime, 0, 0, ScheduleType.ONCE));
    }

    public void scheduleAtFixedRate(Runnable task, long initialDelay, long period, TimeUnit unit) {
        long triggerTime = System.currentTimeMillis() + unit.toMillis(initialDelay);
        taskQueue.add(new ScheduledTask(task, triggerTime, unit.toMillis(period), 0, ScheduleType.FIXED_RATE));
    }

    public void scheduleWithFixedDelay(Runnable task, long initialDelay, long delay, TimeUnit unit) {
        long triggerTime = System.currentTimeMillis() + unit.toMillis(initialDelay);
        taskQueue.add(new ScheduledTask(task, triggerTime, 0, unit.toMillis(delay), ScheduleType.FIXED_DELAY));
    }

    public void setThreadPoolSize(int newSize) {
        synchronized (workerThreads) {
            if (newSize > threadCount) {
                startWorkers(newSize - threadCount);
            } else if (newSize < threadCount) {
                for (int i = 0; i < threadCount - newSize; i++) {
                    workerThreads.get(i).stopWorker();
                }
            }
            threadCount = newSize;
        }
    }

    public void shutdown() {
        isRunning.set(false);
        for (WorkerThread workerThread : workerThreads) {
            workerThread.stopWorker();
        }
        System.out.println("Scheduler shutting down...");
    }
}

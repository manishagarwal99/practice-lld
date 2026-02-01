package org.example._5_taskscheduler;

import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class SchedulerContext {
    public final PriorityBlockingQueue<ScheduledTask> taskQueue;
    public final AtomicBoolean isRunning;

    public SchedulerContext(PriorityBlockingQueue<ScheduledTask> taskQueue, AtomicBoolean isRunning) {
        this.taskQueue = taskQueue;
        this.isRunning = isRunning;
    }
}

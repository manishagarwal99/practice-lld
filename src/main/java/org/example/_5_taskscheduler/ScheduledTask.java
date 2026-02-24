package org.example._5_taskscheduler;

public class ScheduledTask implements Comparable<ScheduledTask> {
    public final Runnable task;
    public long nextExecutionTime;
    public final long period;
    public final long delay;
    public final ScheduleType type;

    // Who is waiting for ME to finish?
    //private final List<ScheduledTask> dependents = new CopyOnWriteArrayList<>();

    // How many tasks am I waiting for?
    //private final AtomicInteger remainingDependencies = new AtomicInteger(0);

    public ScheduledTask(Runnable task, long nextExecutionTime, long period, long delay, ScheduleType type) {
        this.task = task;
        this.nextExecutionTime = nextExecutionTime;
        this.period = period;
        this.delay = delay;
        this.type = type;
    }

    @Override
    public int compareTo(ScheduledTask other) {
        return Long.compare(this.nextExecutionTime, other.nextExecutionTime);
    }
}

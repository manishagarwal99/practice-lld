package org.example._5_taskscheduler;

class WorkerThread implements Runnable {
    private final SchedulerContext context;
    private volatile boolean active = true;

    public WorkerThread(SchedulerContext context) {
        this.context = context;
    }

    public void stopWorker() {
        active = false;
    }

    @Override
    public void run() {
        while (context.isRunning.get() && active) {
            try {
                ScheduledTask task = context.taskQueue.take();
                long now = System.currentTimeMillis();

                if (task.nextExecutionTime > now) {
                    context.taskQueue.add(task);
                    Thread.sleep(task.nextExecutionTime - now);
                    continue;
                }

                task.task.run();

                // Rescheduling logic
                switch (task.type) {
                    case FIXED_RATE:
                        task.nextExecutionTime += task.period;
                        context.taskQueue.add(task);
                        break;
                    case FIXED_DELAY:
                        task.nextExecutionTime = System.currentTimeMillis() + task.delay;
                        context.taskQueue.add(task);
                        break;
                    default:
                        break; // ONCE — no reschedule
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println(Thread.currentThread().getName() + " stopped.");
    }
}

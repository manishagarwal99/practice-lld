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
                ScheduledTask task = context.taskQueue.peek(); //instead of poping from queue, check the top ele first

                if (task == null) {
                    // Queue empty? Wait for a bit or use a condition
                    continue;
                }

                long now = System.currentTimeMillis();

                if (task.nextExecutionTime > now) {
                    Thread.sleep(task.nextExecutionTime - now);
                    continue;
                    //OR
//                    synchronized (context.taskQueue) {
//                        context.taskQueue.wait(task.nextExecutionTime - now);
//                    }
                }else{
                    context.taskQueue.poll();
                }

                // Rescheduling logic

                executeAndRescheduleTask(task);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println(Thread.currentThread().getName() + " stopped.");
    }

    private void executeAndRescheduleTask(ScheduledTask task) {
        task.task.run();

        // T1 is done! Now T1 "frees" its children.
//        for (ScheduledTask dependent : completedTask.dependents) {
//            if (dependent.decrementDependency() == 0) {
//                // Now that all dependencies are met, we can schedule it
//                // You might want to update its triggerTime to 'now'
//                context.taskQueue.add(dependent);
//            }
//        }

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
    }
}

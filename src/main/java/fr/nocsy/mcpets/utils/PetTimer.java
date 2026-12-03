package fr.nocsy.mcpets.utils;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PetTimer {

    @Getter
    private static final Map<PetTimer, ScheduledTask> runningTimers = new ConcurrentHashMap<>();

    @Getter
    private final int cooldown;
    @Getter
    private volatile int remainingTime;
    private final long frequency;

    private volatile ScheduledTask task;

    private final Runnable endingRunnable;

    /**
     * Constructor
     * Frequency giving the tick when repeating the task
     */
    public PetTimer(int cooldown, long frequency, Runnable endingRunnable) {
        this.cooldown = cooldown;
        this.remainingTime = 0;
        this.frequency = frequency;
        this.endingRunnable = endingRunnable;
    }

    public void launch(Runnable runnable) {
        if (isRunning())
            stop(null);
        remainingTime = cooldown;
        final ScheduledTask scheduled = FoliaScheduler.runGlobalTimer(() -> {
            if (cooldown != Integer.MAX_VALUE)
                remainingTime--;
            if (remainingTime <= 0)
                stop(endingRunnable);

            if (runnable != null)
                runnable.run();
        }, 1L, Math.max(1L, frequency));
        this.task = scheduled;
        if (scheduled != null) {
            runningTimers.put(this, scheduled);
        }
    }

    public void stop(Runnable runnable) {
        final ScheduledTask current = this.task;
        this.task = null;
        if (current != null) {
            current.cancel();
        }
        runningTimers.remove(this);
        remainingTime = 0;
        if (runnable != null)
            runnable.run();
    }

    public boolean isRunning() {
        return remainingTime > 0;
    }

    public static void stopAll() {
        for (PetTimer timer : new ArrayList<>(runningTimers.keySet())) {
            timer.stop(null);
        }
        runningTimers.clear();
    }
}

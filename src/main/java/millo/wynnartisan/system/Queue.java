package millo.wynnartisan.system;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Queue {

    private final ExecutorService executor;

    public Queue() {
        this.executor = Executors.newSingleThreadExecutor();
    }

    public void enqueue(Runnable task) {
        executor.submit(() -> {
            try {
                task.run();
            } catch (Exception e) {
                System.err.println("Error executing task in queue: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }



}

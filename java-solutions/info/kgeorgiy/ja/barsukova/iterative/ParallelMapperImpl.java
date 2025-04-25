package info.kgeorgiy.ja.barsukova.iterative;

import info.kgeorgiy.java.advanced.mapper.ParallelMapper;

import java.util.*;
import java.util.function.Function;

public class ParallelMapperImpl implements ParallelMapper {
    private final SyncQueue tasks = new SyncQueue();
    private final List<Thread> threads;
    private boolean isShutdown = false;


    private static class SyncQueue {
        private final Queue<Runnable> tasks;

        SyncQueue() {
            tasks = new ArrayDeque<>();
        }

        synchronized Runnable pollAll(boolean isShutdown) throws InterruptedException {
            while (tasks.isEmpty() && !isShutdown) {
                wait();
            }
            return tasks.poll();

        }

        synchronized <T, R> void creatTasks(Function<? super T, ? extends R> f,
                                            List<? extends T> args, int index, SyncdList<R> res) {
            Runnable task = () -> {
                R result = f.apply(args.get(index));
                res.set(index, result);
            };
            tasks.add(task);
        }


    }

    private static class SyncdList<T> {
        private final List<T> results;
        private int k = 0;

        SyncdList(int size) {
            results = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                results.add(null);
            }
            ;
        }

        synchronized void set(int i, T value) {
            results.set(i, value);
            k++;
            if (k == results.size()) {
                notifyAll();
            }
        }

        synchronized List<T> wairResults() {
            while (k < results.size()) {
                try {

                    wait();
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
            return results;
        }
    }


    public ParallelMapperImpl(int threads) {
        if (threads <= 0) {
            throw new IllegalArgumentException("Number of threads must be positive");
        }

        this.threads = new ArrayList<>(threads);
        for (int i = 0; i < threads; i++) {
            Thread worker = new Thread(() -> {
                try {
                    while (!Thread.interrupted()) {
                        tasks.pollAll(isShutdown).run();
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    Thread.currentThread().interrupt();
                }
            });
            worker.start();
            this.threads.add(worker);
        }
    }

    /**
     * Maps function {@code f} over specified {@code items}.
     * Mapping for each item is performed in parallel.
     *
     * @param f    function for mapper
     * @param args values for mapper
     * @throws InterruptedException if calling thread was interrupted
     */
    @Override
    public <T, R> List<R> map(Function<? super T, ? extends R> f, List<? extends T> args) throws InterruptedException {
        SyncdList<R> res = new SyncdList<>(args.size());

        synchronized (tasks) {
            for (int i = 0; i < args.size(); i++) {
                tasks.creatTasks(f, args, i, res);
            }
            tasks.notifyAll();
        }
        return res.wairResults();
    }

    /**
     * Stops all threads. Easy version: all unfinished mappings are left in undefined state.
     */
    @Override
    public void close() {
        synchronized (tasks) {
            isShutdown = true;
            tasks.notifyAll();
        }

        for (Thread thread : threads) {
            thread.interrupt();
        }

        boolean flag_join =  false;
        for (Thread thread : threads) {
            while (true) {
                try {
                    thread.join();
                    break;
                } catch (InterruptedException e) {
                    flag_join =  true;
                }
            }
        }
        if (flag_join) {
            Thread.currentThread().interrupt();
        }
    }

}
package info.kgeorgiy.ja.barsukova.iterative;

import info.kgeorgiy.java.advanced.iterative.ScalarIP;
import info.kgeorgiy.java.advanced.mapper.ParallelMapper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;


public class IterativeParallelism implements ScalarIP {

    private final ParallelMapper mapper;

    public IterativeParallelism() {
        this.mapper = null;
    }

    public IterativeParallelism(ParallelMapper mapper) {
        this.mapper = mapper;
    }

    private interface Task<T> {
        T compute(int threadIndex, int totalThreads);
    }

    private <T> Thread[] startTherds(int threads, List<T> results, Task<T> task) {
        Thread[] workers = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            final int threadIndex = i;
            workers[i] = new Thread(() -> {
                T result = task.compute(threadIndex, threads);
                results.set(threadIndex, result);

            });
            workers[i].start();
        }
        return workers;
    }

    private <T> List<T> parallelExecute(int threads, Task<T> task) throws InterruptedException {
        if (mapper == null) {
            List<T> results = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                results.add(null);
            }
            Thread[] workers = startTherds(threads, results, task);

            for (Thread worker : workers) {
                worker.join();
            }
            return results;
        } else {
            List<Integer> theard_index = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                theard_index.add(i);
            }
            return mapper.map(i -> task.compute(i, threads), theard_index);
        }
    }

    /**
     * Returns index of the first maximum.
     *
     * @param threads    number of concurrent threads.
     * @param values     values to find maximum in.
     * @param comparator value comparator.
     * @param <T>        value type.
     * @return index of the first maximum in given values.
     * @throws InterruptedException             if executing thread was interrupted.
     * @throws java.util.NoSuchElementException if no values are given.
     */
    @Override
    public <T> int argMax(int threads, List<T> values, Comparator<? super T> comparator) throws InterruptedException {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("List is empty");
        }
        // :NOTE: copy-paste
        List<Integer> results = parallelExecute(threads, (threadIndex, totalThreads) -> {
            int argMax = -1;
            // :NOTE: неравномерное распределение заданий
            for (int j = 0; j * totalThreads + threadIndex < values.size(); j++) {
                int index = j * totalThreads + threadIndex;
                if (argMax == -1 || comparator.compare(values.get(argMax), values.get(index)) < 0) {
                    argMax = index;
                }
            }
            return argMax;
        });

        int argMax = -1;
        int comp;
        for (int result : results) {
            if (result == -1) {
                continue;
            }
            if (argMax == -1 ||
                    (comp = comparator.compare(values.get(argMax), values.get(result))) < 0 ||
                    comp == 0 && argMax > result
            ) {
                argMax = result;
            }
        }
        return argMax;


    }

    /**
     * Returns index of the first minimum.
     *
     * @param threads    number of concurrent threads.
     * @param values     values to find minimum in.
     * @param comparator value comparator.
     * @param <T>        value type.
     * @return index of the first minimum in given values.
     * @throws InterruptedException             if executing thread was interrupted.
     * @throws java.util.NoSuchElementException if no values are given.
     */
    @Override
    public <T> int argMin(int threads, List<T> values, Comparator<? super T> comparator) throws InterruptedException {

        if (values.isEmpty()) {
            throw new IllegalArgumentException("List is empty");
        }
        List<Integer> results = parallelExecute(threads, (threadIndex, totalThreads) -> {
            int argMin = -1;
            for (int j = 0; j * totalThreads + threadIndex < values.size(); j++) {
                int index = j * totalThreads + threadIndex;
                if (argMin == -1 || comparator.compare(values.get(argMin), values.get(index)) > 0) {
                    argMin = index;
                }
            }
            return argMin;
        });

        int argMin = -1;
        int comp;
        for (int result : results) {
            if (result == -1) {
                continue;
            }
            if (argMin == -1 || (comp = comparator.compare(values.get(argMin), values.get(result))) > 0 ||
                    comp == 0 && argMin > result) {
                argMin = result;
            }
        }
        return argMin;
    }

    /**
     * Returns the index of the first value satisfying a predicate.
     *
     * @param threads   number of concurrent threads.
     * @param values    values to test.
     * @param predicate test predicate.
     * @param <T>       value type.
     * @return index of the first value satisfying the predicate, or {@code -1}, if there are none.
     * @throws InterruptedException if executing thread was interrupted.
     */
    @Override
    public <T> int indexOf(int threads, List<T> values, Predicate<? super T> predicate) throws InterruptedException {
        List<Integer> results = parallelExecute(threads, (threadIndex, totalThreads) -> {
            for (int j = 0; j * totalThreads + threadIndex < values.size(); j++) {
                int index = j * totalThreads + threadIndex;
                if (predicate.test(values.get(index))) {
                    return index;
                }
            }
            return -1;
        });
        int res = -1;
        for (int result : results) {
            if (result == -1) {
                continue;
            }
            if (res == -1 || res > result)
                res = result;
        }
        return res;

    }

    /**
     * Returns the index of the last value satisfying a predicate.
     *
     * @param threads   number of concurrent threads.
     * @param values    values to test.
     * @param predicate test predicate.
     * @param <T>       value type.
     * @return index of the last value satisfying the predicate, or {@code -1}, if there are none.
     * @throws InterruptedException if executing thread was interrupted.
     */
    @Override
    public <T> int lastIndexOf(int threads, List<T> values, Predicate<? super T> predicate) throws InterruptedException {
        List<Integer> results = parallelExecute(threads, (threadIndex, totalThreads) -> {
            int lastIndex = -1;
            for (int j = 0; j * totalThreads + threadIndex < values.size(); j++) {
                int index = j * totalThreads + threadIndex;
                if (predicate.test(values.get(index))) {
                    lastIndex = index;
                }
            }
            return lastIndex;
        });

        int res = -1;
        for (int result : results) {
            if (result == -1) {
                continue;
            }
            if (res == -1 || res < result)
                res = result;
        }
        return res;
    }

    /**
     * Returns sum of the indices of the values satisfying a predicate.
     *
     * @param threads   number of concurrent threads.
     * @param values    values to test.
     * @param predicate test predicate.
     * @param <T>       value type.
     * @return sum of the indices of values satisfying the predicate.
     * @throws InterruptedException if executing thread was interrupted.
     */
    @Override
    public <T> long sumIndices(int threads, List<? extends T> values, Predicate<? super T> predicate) throws InterruptedException {
        List<Long> results = parallelExecute(threads, (threadIndex, totalThreads) -> {
            long sum = 0;
            for (int j = 0; j * totalThreads + threadIndex < values.size(); j++) {
                int index = j * totalThreads + threadIndex;
                if (predicate.test(values.get(index))) {
                    sum += index;
                }
            }
            return sum;
        });
        long res = 0;
        for (long result : results) {
            if (result == -1) {
                continue;
            }
            res += result;
        }
        return res;
    }


}


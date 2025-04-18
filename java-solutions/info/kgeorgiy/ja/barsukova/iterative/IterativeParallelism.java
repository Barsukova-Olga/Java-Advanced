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
        return argExtreme(threads, values, comparator, true);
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
        return argExtreme(threads, values, comparator, false);
    }

    private <T> int compareArgs(T argExtreme, T current, Comparator<? super T> comparator, boolean isMax) {
        if (isMax && (comparator.compare(argExtreme, current) < 0) || (!isMax && (comparator.compare(argExtreme, current) > 0))) {
            return 1;
        } else if (comparator.compare(argExtreme, current) == 0) {
            return 0;
        }
        return -1;
    }

    private <T> int argExtreme(int threads, List<T> values, Comparator<? super T> comparator, boolean isMax) throws InterruptedException {

        int chunkSize = (values.size() + threads - 1) / threads;
        if (values.isEmpty()) {
            throw new IllegalArgumentException("List is empty");
        }
        // :NOTE: copy-paste
        List<Integer> results = parallelExecute(threads, (threadIndex, totalThreads) -> {
            int argExtreme = -1;
            // :NOTE: неравномерное распределение заданий
            int start = threadIndex * chunkSize;
            int end = Math.min(start + chunkSize, values.size());
            for (int j = start; j < end; j++) {
                if (argExtreme == -1 || compareArgs(values.get(argExtreme), values.get(j), comparator, isMax) == 1) {
                    argExtreme = j;
                }
            }
            return argExtreme;
        });

        int argExtreme = -1;
        int comp;
        for (int result : results) {
            if (result == -1) {
                continue;
            }
            if (argExtreme == -1 ||
                    ((comp = (compareArgs(values.get(argExtreme), values.get(result), comparator, isMax))) == 1 || comp == 0 && argExtreme > result)) {
                argExtreme = result;
            }
        }
        return argExtreme;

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
        int chunkSize = (values.size() + threads - 1) / threads;
        List<Integer> results = parallelExecute(threads, (threadIndex, totalThreads) -> {
            int start = threadIndex * chunkSize;
            int end = Math.min(start + chunkSize, values.size());
            for (int j = start; j < end; j++) {
                if (predicate.test(values.get(j))) {
                    return j;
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
        int chunkSize = (values.size() + threads - 1) / threads;
        List<Integer> results = parallelExecute(threads, (threadIndex, totalThreads) -> {
            int lastIndex = -1;
            int start = threadIndex * chunkSize;
            int end = Math.min(start + chunkSize, values.size());
            for (int j = start; j < end; j++) {
                if (predicate.test(values.get(j))) {
                    lastIndex = j;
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
        int chunkSize = (values.size() + threads - 1) / threads;
        List<Long> results = parallelExecute(threads, (threadIndex, totalThreads) -> {
            long sum = 0;
            int start = threadIndex * chunkSize;
            int end = Math.min(start + chunkSize, values.size());
            for (int j = start; j < end; j++) {
                if (predicate.test(values.get(j))) {
                    sum += j;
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


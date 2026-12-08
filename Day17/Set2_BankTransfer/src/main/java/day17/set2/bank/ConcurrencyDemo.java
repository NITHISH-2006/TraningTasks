package day17.set2.bank;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;

public final class ConcurrencyDemo {

    private static final int THREADS = 16;
    private static final int INCREMENTS = 50_000;

    private ConcurrencyDemo() {
    }

    public static void runRaceDemos() throws Exception {
        long expected = (long) THREADS * INCREMENTS;
        System.out.println("  threads=" + THREADS + ", increments/thread=" + INCREMENTS
                + ", expected=" + expected);

        Plain plain = new Plain();
        long plainResult = race(plain::increment, plain::value);
        System.out.println("  plain long        -> " + plainResult
                + (plainResult == expected ? " (correct by luck)" : " (lost " + (expected - plainResult) + ")"));

        Sync sync = new Sync();
        long syncResult = race(sync::increment, sync::value);
        System.out.println("  synchronized      -> " + syncResult
                + (syncResult == expected ? " (correct)" : " (WRONG)"));

        AtomicLong atomic = new AtomicLong();
        long atomicResult = race(() -> atomic.incrementAndGet(), atomic::get);
        System.out.println("  AtomicLong        -> " + atomicResult
                + (atomicResult == expected ? " (correct)" : " (WRONG)"));
        System.out.println("  plain += is a non-atomic read-modify-write; synchronized and AtomicLong fix it.");
    }

    public static void runThreadStrategyDemo() throws Exception {
        int tasks = 10_000;
        int sleepMs = 10;
        long platformMs = runOnPlatformPool(tasks, sleepMs);
        long virtualMs = runOnVirtualThreads(tasks, sleepMs);
        System.out.println("  tasks=" + tasks + ", simulated I/O sleep=" + sleepMs + "ms each");
        System.out.printf("  fixed platform pool (200 threads): %d ms%n", platformMs);
        System.out.printf("  virtual-thread-per-task          : %d ms%n", virtualMs);
        System.out.println("  memory: each platform thread reserves ~1MB of stack off-heap, so 10,000");
        System.out.println("  concurrent platform threads would need ~10GB. Virtual threads are small");
        System.out.println("  heap objects multiplexed over a few carrier threads, so they scale cheaply.");
    }

    private static long race(Runnable increment, LongSupplier getter) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int t = 0; t < THREADS; t++) {
            futures.add(pool.submit(() -> {
                start.await();
                for (int i = 0; i < INCREMENTS; i++) {
                    increment.run();
                }
                return null;
            }));
        }
        start.countDown();
        for (Future<?> future : futures) {
            future.get();
        }
        pool.shutdown();
        return getter.getAsLong();
    }

    private static long runOnPlatformPool(int tasks, int sleepMs) throws Exception {
        long start = System.nanoTime();
        try (ExecutorService pool = Executors.newFixedThreadPool(200)) {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < tasks; i++) {
                futures.add(pool.submit(() -> {
                    Thread.sleep(sleepMs);
                    return null;
                }));
            }
            for (Future<?> future : futures) {
                future.get();
            }
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static long runOnVirtualThreads(int tasks, int sleepMs) throws Exception {
        long start = System.nanoTime();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < tasks; i++) {
                futures.add(pool.submit(() -> {
                    Thread.sleep(sleepMs);
                    return null;
                }));
            }
            for (Future<?> future : futures) {
                future.get();
            }
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static final class Plain {
        private long value;

        void increment() {
            value = value + 1;
        }

        long value() {
            return value;
        }
    }

    private static final class Sync {
        private long value;

        synchronized void increment() {
            value++;
        }

        long value() {
            return value;
        }
    }
}

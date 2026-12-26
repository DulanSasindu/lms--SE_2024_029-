package lms;

public class RaceDemo {
    private static volatile int unsafeCount = 0;
    private static int safeCount = 0;
    private static final Object LOCK = new Object();

    private static void incrementUnsafe() {
        unsafeCount++;
    }

    private static void incrementSafe() {
        synchronized (LOCK) {
            safeCount++;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        final int perThread = 1_000_000;

        Thread u1 = new Thread(() -> {
            for (int i = 0; i < perThread; i++) incrementUnsafe();
        });
        Thread u2 = new Thread(() -> {
            for (int i = 0; i < perThread; i++) incrementUnsafe();
        });
        u1.start();
        u2.start();
        u1.join();
        u2.join();

        Thread s1 = new Thread(() -> {
            for (int i = 0; i < perThread; i++) incrementSafe();
        });
        Thread s2 = new Thread(() -> {
            for (int i = 0; i < perThread; i++) incrementSafe();
        });
        s1.start();
        s2.start();
        s1.join();
        s2.join();

        System.out.println("Expected     : " + (perThread * 2));
        System.out.println("Unsynchronized: " + unsafeCount);
        System.out.println("Synchronized : " + safeCount);
    }
}
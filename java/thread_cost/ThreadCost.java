import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadCost {
    static final int COUNT = 10_000;
    static int sum;

    public static void main(String[] args) throws Exception {
        Runnable addOne = () -> sum++;

        for (int round = 1; round <= 5; round++) {
            long direct = callDirectly(addOne);
            long newThread = startNewThread(addOne);
            long pool = submitToPool(addOne);
            System.out.printf("%d회차 | 직접 %,d ns | 새 스레드 %,d ns | 풀 %,d ns%n",
                    round, direct, newThread, pool);
        }
        System.out.println("sum = " + sum);
    }

    static long callDirectly(Runnable task) {
        long start = System.nanoTime();
        for (int i = 0; i < COUNT; i++) {
            task.run();
        }
        return (System.nanoTime() - start) / COUNT;
    }

    static long startNewThread(Runnable task) throws Exception {
        long start = System.nanoTime();
        for (int i = 0; i < COUNT; i++) {
            Thread thread = new Thread(task);
            thread.start();
            thread.join();
        }
        return (System.nanoTime() - start) / COUNT;
    }

    static long submitToPool(Runnable task) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        // 풀이 스레드를 만드는 시간은 빼고 재려고 한 번 먼저 맡긴다
        pool.submit(task).get();

        long start = System.nanoTime();
        for (int i = 0; i < COUNT; i++) {
            pool.submit(task).get();
        }
        long average = (System.nanoTime() - start) / COUNT;
        pool.shutdown();
        return average;
    }
}

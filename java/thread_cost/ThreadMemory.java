import java.lang.management.ManagementFactory;
import java.util.concurrent.CountDownLatch;

public class ThreadMemory {
    static final int LIMIT = Integer.getInteger("limit", 10_000);

    public static void main(String[] args) throws Exception {
        CountDownLatch neverOpens = new CountDownLatch(1);
        int created = 0;
        printHeap(created);

        try {
            while (created < LIMIT) {
                startSleeper(neverOpens);
                created++;
                if (created % 1_000 == 0) {
                    printHeap(created);
                }
            }
        } catch (OutOfMemoryError e) {
            System.out.println(created + "개에서 멈춤: " + e.getMessage());
        }

        String pid = ManagementFactory.getRuntimeMXBean().getName().split("@")[0];
        System.out.println("프로세스 번호 " + pid + " | 다 봤으면 엔터");
        System.in.read();
    }

    static void startSleeper(CountDownLatch neverOpens) {
        Thread thread = new Thread(() -> {
            try {
                neverOpens.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    static void printHeap(int created) {
        // 버려진 객체까지 세지 않으려고 먼저 치운다
        System.gc();
        Runtime runtime = Runtime.getRuntime();
        long usedKb = (runtime.totalMemory() - runtime.freeMemory()) / 1024;
        System.out.printf("%,d개 | 힙 %,d KB%n", created, usedKb);
    }
}

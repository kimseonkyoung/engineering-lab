import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 3번 실험: 세 번째 일꾼은 언제 생기고 언제 사라지나.
 *
 * 1단계: 풀 만들기 + 일 20개 넣기 (Q1)
 * 2단계: 시간에 따라 풀 상태 찍기 (Q3, allowCoreThreadTimeOut 끔)
 * 3단계: 시작 순서 기록 (Q2)
 * 4단계: 실행 인자로 조건 바꾸기 — coreTimeout / keep=100 / queue=unbounded
 *
 * 회사 코드에는 package javalab.threadpool_params; 가 붙어 있고, 저장소 코드는 패키지 줄을 뺐다.
 */
public class ThreadPoolParams {

    static final int CORE = 2;                   // 핵심 수
    static final int MAX = 4;                    // 최대 수
    static final int QUEUE_CAPACITY = 10;        // 대기열 칸 수
    static final int TASK_COUNT = 20;            // 넣을 일 개수
    static final int WORK_MS = 150;              // 일 하나 시간 (Windows에서 실제 약 156ms)
    static final int OBSERVE_INTERVAL_MS = 50;   // 몇 ms마다 볼지
    static final int OBSERVE_MS = 2000;          // 얼마 동안 볼지

    // 3단계: 일꾼 여럿이 동시에 쓰는 것들
    static final AtomicInteger startOrder = new AtomicInteger();              // 시작 순번
    static final Queue<String> startLog = new ConcurrentLinkedQueue<String>(); // 시작 기록

    public static void main(String[] args) throws InterruptedException {
        // 4단계: 실행 인자 읽기. 인자가 없으면 2단계와 똑같음
        boolean coreTimeout = false;
        long keepAliveMs = 500;
        boolean unbounded = false;
        for (String arg : args) {
            if (arg.equals("coreTimeout")) coreTimeout = true;
            else if (arg.startsWith("keep=")) keepAliveMs = Long.parseLong(arg.substring(5));
            else if (arg.equals("queue=unbounded")) unbounded = true;
        }
        System.out.println("조건: coreTimeout=" + coreTimeout
                + " keepAliveMs=" + keepAliveMs + " unbounded=" + unbounded);

        BlockingQueue<Runnable> queue = unbounded
                ? new LinkedBlockingQueue<Runnable>()                 // 크기 제한 없음
                : new ArrayBlockingQueue<Runnable>(QUEUE_CAPACITY);   // 10칸

        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                CORE, MAX, keepAliveMs, TimeUnit.MILLISECONDS, queue);   // 거부 정책 생략 = AbortPolicy
        pool.allowCoreThreadTimeOut(coreTimeout);

        String.format("%d", 0);                  // 준비 운동: String.format 첫 호출 비용을 시간 재기 전에 치름
        long startNanos = System.nanoTime();     // 시간 기준점 (main 혼자 씀)
        List<String> submitLog = new ArrayList<String>();   // 넣는 동안의 상태 (main 혼자 씀)
        int rejected = 0;

        for (int i = 0; i < TASK_COUNT; i++) {
            final int taskId = i;                // 람다 안에서 쓰려면 바뀌지 않는 변수여야 함
            String result;
            try {
                pool.execute(() -> {
                    int order = startOrder.incrementAndGet();      // 3단계: 시작하자마자 순번 받기
                    startLog.add(String.format("start#%2d task%2d %s",
                            order, taskId, Thread.currentThread().getName()));
                    sleep(WORK_MS);
                });
                result = "accepted";
            } catch (RejectedExecutionException e) {
                result = "REJECTED";             // 잡지 않으면 main이 task 14에서 죽음
                rejected++;
            }
            submitLog.add(String.format("task %2d %-8s poolSize=%d active=%d queue=%d",
                    i, result, pool.getPoolSize(), pool.getActiveCount(), pool.getQueue().size()));
        }
        long submitMicros = (System.nanoTime() - startNanos) / 1_000;

        // 넣는 동안 콘솔에 찍으면 그만큼 늦어져 "한꺼번에 넣기"가 깨지므로, 다 넣은 뒤에 찍는다
        System.out.println("-- submit");
        for (String line : submitLog) {
            System.out.println(line);
        }
        System.out.println("submitTime=" + submitMicros + "us rejected=" + rejected);

        System.out.println("-- over time");
        String lastLine = "";                    // 직전에 찍은 상태 (main 혼자 씀)
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
        while (elapsedMs <= OBSERVE_MS) {
            String line = String.format("poolSize=%d active=%d queue=%d",
                    pool.getPoolSize(), pool.getActiveCount(), pool.getQueue().size());
            if (!line.equals(lastLine)) {        // 바뀌었을 때만 찍음
                System.out.printf("%6dms %s%n", elapsedMs, line);
                lastLine = line;
            }
            Thread.sleep(OBSERVE_INTERVAL_MS);
            elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
        }
        System.out.printf("%6dms (관찰 끝, 이후 변화 없음)%n", elapsedMs);
        System.out.printf("largestPoolSize=%d completed=%d%n",
                pool.getLargestPoolSize(), pool.getCompletedTaskCount());

        // 3단계: 시작 순서. 일이 다 끝난 뒤라 더 들어올 줄이 없음
        System.out.println("-- start order");
        for (String line : startLog) {
            System.out.println(line);
        }

        pool.shutdown();
    }

    static void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

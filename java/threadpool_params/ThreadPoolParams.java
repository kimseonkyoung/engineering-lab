import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 3번 실험 (진행 중, 2단계까지): 세 번째 일꾼은 언제 생기고 언제 사라지나.
 *
 * 1단계: 풀 만들기 + 일 20개 넣기 (Q1)
 * 2단계: 시간에 따라 풀 상태 찍기 (Q3, allowCoreThreadTimeOut 끔)
 * 3단계(예정): 시작 순서 기록 (Q2)
 * 4단계(예정): 실행 인자로 coreTimeout · keep · queue 바꾸기 (Q3 켬, Q4)
 *
 * 회사 코드에는 package javalab.threadpool_params; 가 붙어 있고, 저장소 코드는 패키지 줄을 뺐다.
 */
public class ThreadPoolParams {

    static final int CORE = 2;                   // 핵심 수
    static final int MAX = 4;                    // 최대 수
    static final int QUEUE_CAPACITY = 10;        // 대기열 칸 수
    static final int TASK_COUNT = 20;            // 넣을 일 개수
    static final int WORK_MS = 150;              // 일 하나 시간 (Windows에서 실제 약 156ms)
    static final int KEEP_ALIVE_MS = 500;        // 유지 시간
    static final int OBSERVE_INTERVAL_MS = 50;   // 몇 ms마다 볼지
    static final int OBSERVE_MS = 2000;          // 얼마 동안 볼지

    public static void main(String[] args) throws InterruptedException {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                CORE, MAX, KEEP_ALIVE_MS, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<Runnable>(QUEUE_CAPACITY));   // 거부 정책 생략 = AbortPolicy

        String.format("%d", 0);                  // 준비 운동: String.format 첫 호출 비용을 시간 재기 전에 치름
        long startNanos = System.nanoTime();     // 시간 기준점 (main 혼자 씀)
        List<String> submitLog = new ArrayList<String>();   // 넣는 동안의 상태 (main 혼자 씀)

        for (int i = 0; i < TASK_COUNT; i++) {
            String result;
            try {
                pool.execute(() -> sleep(WORK_MS));
                result = "accepted";
            } catch (RejectedExecutionException e) {
                result = "REJECTED";             // 잡지 않으면 main이 task 14에서 죽음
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
        System.out.println("submitTime=" + submitMicros + "us");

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

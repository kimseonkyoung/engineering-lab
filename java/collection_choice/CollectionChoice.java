import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Random;
import java.util.TreeMap;

public class CollectionChoice {
    static final int COUNT = 100_000;
    static final int MIDDLE_COUNT = 50_000;
    static final int JOB_COUNT = 10_000;

    public static void main(String[] args) {
        for (int round = 1; round <= 3; round++) {
            double arrayList = removeFromFront(new ArrayList<>());
            double linkedList = pollFromFront(new LinkedList<>());
            double arrayDeque = pollFromFront(new ArrayDeque<>());
            System.out.printf("%d회차 | ArrayList %.1f ms | LinkedList %.1f ms | ArrayDeque %.1f ms%n",
                    round, arrayList, linkedList, arrayDeque);

            double arrayListMiddle = insertIntoMiddle(new ArrayList<>());
            double linkedListMiddle = insertIntoMiddle(new LinkedList<>());
            System.out.printf("  가운데 넣기 | ArrayList %.1f ms | LinkedList %.1f ms%n",
                    arrayListMiddle, linkedListMiddle);

            System.out.printf("  작은 것부터 | ArrayList %.1f ms | PriorityQueue %.1f ms | TreeMap %.1f ms%n",
                    keepSortedWithList(), pollFromPriorityQueue(), pollFromTreeMap());
        }
    }

    static double removeFromFront(List<Integer> list) {
        for (int i = 0; i < COUNT; i++) {
            list.add(i);
        }

        long start = System.nanoTime();
        while (!list.isEmpty()) {
            list.remove(0);
        }
        return elapsedMillis(start);
    }

    static double pollFromFront(Queue<Integer> queue) {
        for (int i = 0; i < COUNT; i++) {
            queue.add(i);
        }

        long start = System.nanoTime();
        while (!queue.isEmpty()) {
            queue.poll();
        }
        return elapsedMillis(start);
    }

    static double insertIntoMiddle(List<Integer> list) {
        long start = System.nanoTime();
        for (int i = 0; i < MIDDLE_COUNT; i++) {
            list.add(list.size() / 2, i);
        }
        return elapsedMillis(start);
    }

    static double keepSortedWithList() {
        Random random = new Random(1);
        List<Integer> list = new ArrayList<>();
        long start = System.nanoTime();
        for (int i = 0; i < JOB_COUNT; i++) {
            list.add(random.nextInt());
            list.add(random.nextInt());
            Collections.sort(list);
            list.remove(0);
        }
        return elapsedMillis(start);
    }

    static double pollFromPriorityQueue() {
        Random random = new Random(1);
        PriorityQueue<Integer> queue = new PriorityQueue<>();
        long start = System.nanoTime();
        for (int i = 0; i < JOB_COUNT; i++) {
            queue.add(random.nextInt());
            queue.add(random.nextInt());
            queue.poll();
        }
        return elapsedMillis(start);
    }

    static double pollFromTreeMap() {
        Random random = new Random(1);
        TreeMap<Integer, Integer> map = new TreeMap<>();
        long start = System.nanoTime();
        for (int i = 0; i < JOB_COUNT; i++) {
            map.put(random.nextInt(), i);
            map.put(random.nextInt(), i);
            map.pollFirstEntry();
        }
        return elapsedMillis(start);
    }

    static double elapsedMillis(long start) {
        return (System.nanoTime() - start) / 1_000_000.0;
    }
}

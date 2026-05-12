import java.util.Random;

public class Main {

    public static void main(String[] args) {

        int ARRAY_SIZE = 10000;
        int SEARCH_COUNT = 100;
        int DELETE_COUNT = 1000;
        int MAX_VALUE = 100000;

        Random rand = new Random();

        // 1. Генерация массива
        int[] data = new int[ARRAY_SIZE];
        for (int i = 0; i < ARRAY_SIZE; i++) {
            data[i] = rand.nextInt(MAX_VALUE) + 1;
        }

        FenwickTree tree = new FenwickTree(MAX_VALUE);

        // 2. Вставка
        long[] insertTime = new long[ARRAY_SIZE];
        long[] insertOps = new long[ARRAY_SIZE];

        for (int i = 0; i < ARRAY_SIZE; i++) {
            long start = System.nanoTime();
            tree.add(data[i]);
            long end = System.nanoTime();
            insertTime[i] = end - start;
            insertOps[i] = tree.getOpCount();
        }

        // 3. Поиск
        int[] searchValues = new int[SEARCH_COUNT];
        for (int i = 0; i < SEARCH_COUNT; i++) {
            searchValues[i] = data[rand.nextInt(ARRAY_SIZE)];
        }

        long[] searchTime = new long[SEARCH_COUNT];
        long[] searchOps = new long[SEARCH_COUNT];

        for (int i = 0; i < SEARCH_COUNT; i++) {
            long start = System.nanoTime();
            tree.search(searchValues[i]);
            long end = System.nanoTime();
            searchTime[i] = end - start;
            searchOps[i] = tree.getOpCount();
        }

        // 4. Удаление
        int[] deleteValues = new int[DELETE_COUNT];
        for (int i = 0; i < DELETE_COUNT; i++) {
            deleteValues[i] = data[rand.nextInt(ARRAY_SIZE)];
        }

        long[] deleteTime = new long[DELETE_COUNT];
        long[] deleteOps = new long[DELETE_COUNT];

        for (int i = 0; i < DELETE_COUNT; i++) {
            long start = System.nanoTime();
            tree.delete(deleteValues[i]);
            long end = System.nanoTime();
            deleteTime[i] = end - start;
            deleteOps[i] = tree.getOpCount();
        }

        // 5. Средние значения
        double avgInsertTime = average(insertTime);
        double avgInsertOps = average(insertOps);
        double avgSearchTime = average(searchTime);
        double avgSearchOps = average(searchOps);
        double avgDeleteTime = average(deleteTime);
        double avgDeleteOps = average(deleteOps);

        // 6. Вывод результатов
        System.out.println("========== РЕЗУЛЬТАТЫ ЭКСПЕРИМЕНТА ==========");
        System.out.println("Вставка:  " + avgInsertTime + " нс,  " + avgInsertOps + " операций");
        System.out.println("Поиск:    " + avgSearchTime + " нс,  " + avgSearchOps + " операций");
        System.out.println("Удаление: " + avgDeleteTime + " нс,  " + avgDeleteOps + " операций");
        System.out.println();
        System.out.println("Теория: log2(100000) ≈ 16.6");
        System.out.println("Поиск — O(1) = 2 операции");
    }

    private static double average(long[] arr) {
        long sum = 0;
        for (long v : arr) {
            sum += v;
        }
        return (double) sum / arr.length;
    }
}

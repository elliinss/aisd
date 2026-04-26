import java.util.Arrays;

/**
 * Реализация алгоритма Краскала на МАССИВАХ.
 * Рёбра хранятся в обычном массиве Edge[], сортируются Arrays.sort().
 *
 * Возвращает объект Result, содержащий:
 *   - вес минимального остовного дерева;
 *   - список рёбер MST (в порядке добавления);
 *   - количество итераций алгоритма;
 *   - время выполнения в наносекундах.
 *
 * Что считается "итерацией" в данной реализации:
 *   1) каждое сравнение в сортировке (оценивается через n log n);
 *   2) каждый проход главного цикла по рёбрам;
 *   3) каждый вызов find / union.
 * Мы ведём единый счётчик iterations — это корректно отражает
 * зависимость количества элементарных действий от размера входа.
 */
public class KruskalArray {

    public static class Result {
        public final double totalWeight;
        public final Edge[] mst;          // ровно n-1 рёбер в связном графе
        public final long iterations;
        public final long timeNs;

        public Result(double w, Edge[] mst, long it, long ns) {
            this.totalWeight = w;
            this.mst = mst;
            this.iterations = it;
            this.timeNs = ns;
        }
    }

    /**
     * @param n       количество вершин
     * @param edges   массив рёбер
     */
    public static Result run(int n, Edge[] edges) {
        long iterations = 0;
        long t0 = System.nanoTime();

        // --- 1. Сортировка рёбер по неубыванию веса --------------------------
        // Arrays.sort на массиве объектов использует TimSort: O(E log E)
        Arrays.sort(edges);
        // Для честности учёта: добавим E*log2(E) как оценку шагов сравнения.
        int E = edges.length;
        if (E > 1) {
            iterations += (long) (E * (Math.log(E) / Math.log(2)));
        }

        // --- 2. Основной цикл алгоритма Краскала -----------------------------
        DisjointSet dsu = new DisjointSet(n);
        Edge[] mst = new Edge[n - 1];
        int mstIndex = 0;
        double totalWeight = 0.0;

        for (int i = 0; i < E && mstIndex < n - 1; i++) {
            iterations++;                           // проход по ребру
            Edge e = edges[i];
            int ru = dsu.find(e.u);
            iterations++;                           // вызов find
            int rv = dsu.find(e.v);
            iterations++;                           // вызов find
            if (ru != rv) {
                dsu.union(ru, rv);
                iterations++;                       // вызов union
                mst[mstIndex++] = e;
                totalWeight += e.w;
            }
        }

        long t1 = System.nanoTime();

        // Если граф несвязный — в mst будут null'ы, это валидный случай
        // (вернём всё что удалось построить, усечём до реальной длины).
        if (mstIndex < n - 1) {
            mst = Arrays.copyOf(mst, mstIndex);
        }

        return new Result(totalWeight, mst, iterations, t1 - t0);
    }
}

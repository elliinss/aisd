import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Реализация алгоритма Краскала на КОЛЛЕКЦИЯХ (java.util).
 * Рёбра хранятся в ArrayList&lt;Edge&gt;, сортируются Collections.sort().
 * Результирующее MST тоже собирается в ArrayList&lt;Edge&gt;.
 *
 * Алгоритмически идентична KruskalArray, но использует обёртки
 * над примитивами и динамические списки — для честного сравнения
 * производительности массивной и коллекционной реализаций.
 */
public class KruskalCollection {

    public static class Result {
        public final double totalWeight;
        public final List<Edge> mst;
        public final long iterations;
        public final long timeNs;

        public Result(double w, List<Edge> mst, long it, long ns) {
            this.totalWeight = w;
            this.mst = mst;
            this.iterations = it;
            this.timeNs = ns;
        }
    }

    public static Result run(int n, List<Edge> edges) {
        long iterations = 0;
        long t0 = System.nanoTime();

        // --- 1. Сортировка -----------------------------------------------
        Collections.sort(edges);
        int E = edges.size();
        if (E > 1) {
            iterations += (long) (E * (Math.log(E) / Math.log(2)));
        }

        // --- 2. Основной цикл --------------------------------------------
        DisjointSet dsu = new DisjointSet(n);
        List<Edge> mst = new ArrayList<>(n - 1);
        double totalWeight = 0.0;

        for (Edge e : edges) {
            iterations++;
            int ru = dsu.find(e.u);
            iterations++;
            int rv = dsu.find(e.v);
            iterations++;
            if (ru != rv) {
                dsu.union(ru, rv);
                iterations++;
                mst.add(e);
                totalWeight += e.w;
                if (mst.size() == n - 1) break;
            }
        }

        long t1 = System.nanoTime();
        return new Result(totalWeight, mst, iterations, t1 - t0);
    }
}

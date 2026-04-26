/**
 * Система непересекающихся множеств (Union-Find / DSU).
 * Оптимизации:
 *   - сжатие пути (path compression) в find;
 *   - объединение по рангу (union by rank).
 * Такая реализация даёт амортизированную сложность одной операции
 *   O(alpha(n)), где alpha — обратная функция Аккермана (практически константа).
 *
 * Счётчик итераций ведётся внешним кодом (алгоритмом Краскала),
 * поэтому здесь мы просто возвращаем результаты операций.
 */
public class DisjointSet {
    private final int[] parent;
    private final int[] rank;

    public DisjointSet(int n) {
        parent = new int[n];
        rank = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i; // изначально каждая вершина в своём множестве
        }
    }

    /** Найти представителя множества со сжатием пути. */
    public int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]]; // path halving — компактнее рекурсии
            x = parent[x];
        }
        return x;
    }

    /**
     * Объединить два множества. Возвращает true, если объединение
     * действительно произошло (т. е. вершины были в разных множествах).
     */
    public boolean union(int x, int y) {
        int rx = find(x);
        int ry = find(y);
        if (rx == ry) return false;

        if (rank[rx] < rank[ry]) {
            parent[rx] = ry;
        } else if (rank[rx] > rank[ry]) {
            parent[ry] = rx;
        } else {
            parent[ry] = rx;
            rank[rx]++;
        }
        return true;
    }
}

/**
 * Ребро графа с весом.
 * Используется как в массивной, так и в коллекционной реализациях.
 * Реализует Comparable, чтобы можно было сортировать рёбра по весу.
 */
public class Edge implements Comparable<Edge> {
    public final int u;       // первая вершина
    public final int v;       // вторая вершина
    public final double w;    // вес ребра

    public Edge(int u, int v, double w) {
        this.u = u;
        this.v = v;
        this.w = w;
    }

    @Override
    public int compareTo(Edge other) {
        return Double.compare(this.w, other.w);
    }

    @Override
    public String toString() {
        return String.format("(%d-%d, w=%.3f)", u, v, w);
    }
}

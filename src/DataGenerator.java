import java.io.*;
import java.util.*;

/**
 * Генератор входных данных для алгоритма Краскала.
 *   первая строка: N  E
 *   далее E строк:  u  v  w
 *
 * Каждый граф гарантированно СВЯЗЕН: мы сначала добавляем случайный
 * остов (перестановка вершин), а затем добавляем дополнительные случайные
 * рёбра до нужной плотности. Веса — вещественные числа в [0, 1).
 */
public class DataGenerator {

    public static void main(String[] args) throws IOException {
        String outDir = args.length > 0 ? args[0] : "data";
        new File(outDir).mkdirs();

        // Размеры: от 100 до 10000 вершин.
        // Сгенерируем 60 наборов — попадаем в требуемые "50-100 наборов".
        int[] sizes = new int[60];
        // Логарифмическая сетка, чтобы точки были равномерно распределены
        // на графике в log-шкале.
        double logMin = Math.log(100);
        double logMax = Math.log(10000);
        for (int i = 0; i < sizes.length; i++) {
            sizes[i] = (int) Math.round(Math.exp(logMin + (logMax - logMin) * i / (sizes.length - 1)));
        }

        Random rnd = new Random(42); // фиксированный seed — воспроизводимость

        int index = 0;
        for (int n : sizes) {
            index++;
            // Плотность графа: E ≈ n * log2(n) — разумный "разреженный" случай,
            // при котором алгоритм Краскала особенно хорош.
            int targetE = (int) Math.max(n - 1, n * (Math.log(n) / Math.log(2)));
            generateOne(outDir, index, n, targetE, rnd);
        }

        System.out.println("Сгенерировано " + sizes.length + " наборов в папке " + outDir);
    }

    private static void generateOne(String dir, int index, int n, int targetE, Random rnd)
            throws IOException {
        Set<Long> used = new HashSet<>(targetE * 2);
        List<int[]> edges = new ArrayList<>(targetE);
        List<Double> weights = new ArrayList<>(targetE);

        // 1) Связующий остов: случайная перестановка вершин, цепочка
        Integer[] perm = new Integer[n];
        for (int i = 0; i < n; i++) perm[i] = i;
        Collections.shuffle(Arrays.asList(perm), rnd);
        for (int i = 1; i < n; i++) {
            int u = perm[i - 1], v = perm[i];
            addEdge(u, v, rnd.nextDouble(), edges, weights, used);
        }

        // 2) Добавляем дополнительные случайные рёбра до targetE
        int attempts = 0;
        int maxAttempts = targetE * 10;
        while (edges.size() < targetE && attempts < maxAttempts) {
            int u = rnd.nextInt(n);
            int v = rnd.nextInt(n);
            attempts++;
            if (u == v) continue;
            addEdge(u, v, rnd.nextDouble(), edges, weights, used);
        }

        // 3) Запись в файл
        String fname = String.format("%s/graph_%03d_n%d.txt", dir, index, n);
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(fname)))) {
            pw.println(n + " " + edges.size());
            for (int i = 0; i < edges.size(); i++) {
                int[] e = edges.get(i);
                pw.printf(Locale.US, "%d %d %.6f%n", e[0], e[1], weights.get(i));
            }
        }
    }

    private static void addEdge(int u, int v, double w,
                                List<int[]> edges, List<Double> weights, Set<Long> used) {
        long key = ((long) Math.min(u, v) << 20) | Math.max(u, v);
        if (used.contains(key)) return;
        used.add(key);
        edges.add(new int[]{u, v});
        weights.add(w);
    }
}

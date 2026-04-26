import java.io.*;
import java.util.*;

/**
 * Основной запускатор эксперимента.
 *
 * Что делает:
 *   1. Находит все файлы data/graph_*.txt
 *   2. Для каждого файла:
 *      - считывает граф В ПАМЯТЬ (до запуска алгоритма!);
 *      - несколько раз запускает KruskalArray и KruskalCollection;
 *      - усредняет показатели времени и итераций;
 *   3. Пишет результаты в results/results.csv
 *
 * ВАЖНО: по условию задачи "измерять надо ТОЛЬКО показатели алгоритма
 * (без ввода, без считываний)". Поэтому чтение файла выполняется ДО того,
 * как запускается замер времени внутри KruskalArray.run / KruskalCollection.run.
 */
public class Benchmark {

    private static final int WARMUP_RUNS = 1;    // прогрев JIT
    private static final int MEASURED_RUNS = 5;  // замеры, результаты усредняются

    public static void main(String[] args) throws IOException {
        String dataDir = args.length > 0 ? args[0] : "data";
        String outCsv  = args.length > 1 ? args[1] : "results/results.csv";

        File dir = new File(dataDir);
        File[] files = dir.listFiles((d, name) -> name.startsWith("graph_") && name.endsWith(".txt"));
        if (files == null || files.length == 0) {
            System.err.println("Нет файлов в " + dataDir + ". Сначала запустите DataGenerator.");
            return;
        }
        Arrays.sort(files, Comparator.comparing(File::getName));

        new File(outCsv).getParentFile().mkdirs();
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(outCsv)))) {
            pw.println("file,N,E,arr_time_ns,arr_iter,col_time_ns,col_iter,mst_weight");

            int k = 0;
            for (File f : files) {
                k++;
                // --- Чтение графа в память (ВНЕ замера) ------------------------
                int[] meta = new int[2];
                Edge[] edgesArr = readEdgesArray(f, meta);
                int n = meta[0];
                int e = meta[1];
                List<Edge> edgesList = new ArrayList<>(e);
                for (Edge edge : edgesArr) edgesList.add(edge);

                // --- Прогрев -------------------------------------------------
                for (int i = 0; i < WARMUP_RUNS; i++) {
                    KruskalArray.run(n, edgesArr.clone());
                    KruskalCollection.run(n, new ArrayList<>(edgesList));
                }

                // --- Замеры: усредняем ---------------------------------------
                long arrTimeSum = 0, arrIterSum = 0;
                long colTimeSum = 0, colIterSum = 0;
                double mstWeight = 0.0;
                for (int i = 0; i < MEASURED_RUNS; i++) {
                    // Клонируем, т.к. sort портит порядок рёбер в исходном массиве/листе.
                    KruskalArray.Result r1 = KruskalArray.run(n, edgesArr.clone());
                    KruskalCollection.Result r2 = KruskalCollection.run(n, new ArrayList<>(edgesList));
                    arrTimeSum += r1.timeNs;
                    arrIterSum += r1.iterations;
                    colTimeSum += r2.timeNs;
                    colIterSum += r2.iterations;
                    mstWeight = r1.totalWeight;
                }
                long arrTime = arrTimeSum / MEASURED_RUNS;
                long arrIter = arrIterSum / MEASURED_RUNS;
                long colTime = colTimeSum / MEASURED_RUNS;
                long colIter = colIterSum / MEASURED_RUNS;

                pw.printf(Locale.US, "%s,%d,%d,%d,%d,%d,%d,%.6f%n",
                        f.getName(), n, e, arrTime, arrIter, colTime, colIter, mstWeight);

                if (k % 5 == 0 || k == files.length) {
                    System.out.printf("[%d/%d] N=%d, E=%d, arr=%.3f ms, col=%.3f ms%n",
                            k, files.length, n, e, arrTime / 1e6, colTime / 1e6);
                }
            }
        }
        System.out.println("Готово. Результаты: " + outCsv);
    }

    /** Считывает граф из файла формата "N E\nu v w\n...". */
    private static Edge[] readEdgesArray(File f, int[] meta) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            StringTokenizer st = new StringTokenizer(br.readLine());
            int n = Integer.parseInt(st.nextToken());
            int e = Integer.parseInt(st.nextToken());
            meta[0] = n; meta[1] = e;
            Edge[] edges = new Edge[e];
            for (int i = 0; i < e; i++) {
                st = new StringTokenizer(br.readLine());
                int u = Integer.parseInt(st.nextToken());
                int v = Integer.parseInt(st.nextToken());
                double w = Double.parseDouble(st.nextToken());
                edges[i] = new Edge(u, v, w);
            }
            return edges;
        }
    }
}

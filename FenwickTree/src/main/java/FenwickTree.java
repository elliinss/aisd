public class FenwickTree {

    private int[] tree;      // дерево Фенвика
    private int[] freq;      // массив частот
    private int maxValue;    // максимальное значение
    private long opCount;    // счётчик операций

    public FenwickTree(int maxValue) {
        this.maxValue = maxValue;
        this.tree = new int[maxValue + 1];
        this.freq = new int[maxValue + 1];
        this.opCount = 0;
    }

    // сброс счётчика
    public void resetCounter() {
        opCount = 0;
    }

    // получить количество операций
    public long getOpCount() {
        return opCount;
    }

    // внутреннее обновление дерева
    private void update(int index, int delta) {
        opCount++;
        while (index <= maxValue) {
            opCount++;
            tree[index] += delta;
            index += index & (-index);  // lowbit
        }
    }

    // добавление элемента
    public boolean add(int value) {
        resetCounter();
        opCount++;
        if (value < 1 || value > maxValue) {
            return false;
        }
        opCount++;
        freq[value]++;
        update(value, 1);
        return true;
    }

    // удаление элемента
    public boolean delete(int value) {
        resetCounter();
        opCount++;
        if (value < 1 || value > maxValue) {
            return false;
        }
        opCount++;
        if (freq[value] == 0) {
            return false;
        }
        opCount++;
        freq[value]--;
        update(value, -1);
        return true;
    }

    // поиск элемента
    public boolean search(int value) {
        resetCounter();
        opCount++;
        if (value < 1 || value > maxValue) {
            return false;
        }
        opCount++;
        return freq[value] > 0;
    }

    // общее количество элементов
    public int size() {
        int sum = 0;
        for (int i = 1; i <= maxValue; i++) {
            sum += freq[i];
        }
        return sum;
    }
}
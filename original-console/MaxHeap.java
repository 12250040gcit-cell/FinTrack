public class MaxHeap {
    String[] names;
    double[] totals;
    int size = 0;

    public MaxHeap(int capacity) {
        names = new String[capacity];
        totals = new double[capacity];
    }

    public boolean isEmpty() { return size == 0; }

    public void insert(String name, double total) {
        names[size] = name;
        totals[size] = total;
        int i = size;
        size++;
        while (i > 0 && totals[i] > totals[(i - 1) / 2]) {
            swap(i, (i - 1) / 2);
            i = (i - 1) / 2;
        }
    }

    String maxName;
    double maxTotal;

    public void extractMax() {
        maxName = names[0];
        maxTotal = totals[0];
        size--;
        names[0] = names[size];
        totals[0] = totals[size];
        int i = 0;
        while (true) {
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            int biggest = i;
            if (left < size && totals[left] > totals[biggest]) biggest = left;
            if (right < size && totals[right] > totals[biggest]) biggest = right;
            if (biggest == i) break;
            swap(i, biggest);
            i = biggest;
        }
    }

    private void swap(int i, int j) {
        String n = names[i]; names[i] = names[j]; names[j] = n;
        double t = totals[i]; totals[i] = totals[j]; totals[j] = t;
    }
}

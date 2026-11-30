public class Sorter {
    // field: 1 = date, 2 = amount, 3 = category
    public static int compare(Transaction a, Transaction b, int field) {
        if (field == 1) return Util.compare(a.date, b.date);
        if (field == 2) {
            if (a.amount < b.amount) return -1;
            if (a.amount > b.amount) return 1;
            return 0;
        }
        return Util.compareIgnoreCase(a.category, b.category);
    }

    // ---------- merge sort ----------
    public static void mergeSort(Transaction[] a, int field) {
        if (a.length < 2) return;
        mergeSort(a, new Transaction[a.length], 0, a.length - 1, field);
    }

    private static void mergeSort(Transaction[] a, Transaction[] temp, int lo, int hi, int field) {
        if (lo >= hi) return;
        int mid = (lo + hi) / 2;
        mergeSort(a, temp, lo, mid, field);
        mergeSort(a, temp, mid + 1, hi, field);

        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) {
            if (compare(a[i], a[j], field) <= 0) temp[k++] = a[i++];
            else temp[k++] = a[j++];
        }
        while (i <= mid) temp[k++] = a[i++];
        while (j <= hi) temp[k++] = a[j++];
        for (k = lo; k <= hi; k++) a[k] = temp[k];
    }

    // ---------- quicksort ----------
    public static void quickSort(Transaction[] a, int field) {
        quickSort(a, 0, a.length - 1, field);
    }

    private static void quickSort(Transaction[] a, int lo, int hi, int field) {
        if (lo >= hi) return;
        swap(a, (lo + hi) / 2, hi);          // middle element as pivot, moved to the end
        Transaction pivot = a[hi];
        int i = lo;
        for (int j = lo; j < hi; j++) {
            if (compare(a[j], pivot, field) < 0) {
                swap(a, i, j);
                i++;
            }
        }
        swap(a, i, hi);
        quickSort(a, lo, i - 1, field);
        quickSort(a, i + 1, hi, field);
    }

    private static void swap(Transaction[] a, int i, int j) {
        Transaction t = a[i];
        a[i] = a[j];
        a[j] = t;
    }
}

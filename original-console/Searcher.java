public class Searcher {
    public static int firstIndex(Transaction[] a, Transaction key, int field) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (Sorter.compare(a[mid], key, field) < 0) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }
}

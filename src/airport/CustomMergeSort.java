package airport;

import java.util.Comparator;

public class CustomMergeSort {

    public static <T> void sort(T[] a, Comparator<T> comparator) {
        if (a == null || a.length <= 1) return;
        @SuppressWarnings("unchecked")
        T[] aux = (T[]) new Object[a.length];
        sort(a, aux, 0, a.length - 1, comparator);
    }

    private static <T> void sort(T[] a, T[] aux, int lo, int hi, Comparator<T> cmp) {
        if (hi <= lo) return;
        int mid = lo + (hi - lo) / 2;
        sort(a, aux, lo, mid, cmp);
        sort(a, aux, mid + 1, hi, cmp);
        merge(a, aux, lo, mid, hi, cmp);
    }

    private static <T> void merge(T[] a, T[] aux, int lo, int mid, int hi, Comparator<T> cmp) {
        for (int k = lo; k <= hi; k++) {
            aux[k] = a[k];
        }
        int i = lo;
        int j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            if (i > mid) {
                a[k] = aux[j++];
            } else if (j > hi) {
                a[k] = aux[i++];
            } else if (cmp.compare(aux[j], aux[i]) < 0) {
                a[k] = aux[j++];
            } else {
                a[k] = aux[i++];
            }
        }
    }
}

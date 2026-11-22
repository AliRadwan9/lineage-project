package pedigree;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.NoSuchElementException;

/**
 * Tas binaire minimum générique indexé à 0.
 * Supporte l'ordre naturel (Comparable) ou un Comparator personnalisé,
 * ainsi que l'accès direct par indice pour le tirage aléatoire uniforme.
 *
 * @param <T> type des éléments stockés dans le tas
 */
public class MinHeap<T> {
    private final ArrayList<T> heap;
    private final Comparator<? super T> comparator;

    /**
     * Construit un tas utilisant l'ordre naturel des éléments (Comparable).
     */
    public MinHeap() {
        this(null);
    }

    /**
     * Construit un tas utilisant un comparateur spécifique.
     *
     * @param comparator le comparateur définissant l'ordre de priorité (null pour ordre naturel)
     */
    public MinHeap(Comparator<? super T> comparator) {
        this.heap = new ArrayList<>();
        this.comparator = comparator;
    }

    /**
     * Retourne le nombre d'éléments dans le tas.
     */
    public int size() {
        return heap.size();
    }

    /**
     * Vérifie si le tas est vide.
     */
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    /**
     * Insère un élément dans le tas en O(log n).
     *
     * @param item l'élément à insérer
     */
    public void insert(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Impossible d'insérer un élément null dans le tas.");
        }
        heap.add(item);
        swim(heap.size() - 1);
    }

    /**
     * Consulte l'élément minimum sans le retirer en O(1).
     *
     * @return l'élément minimum
     */
    public T peekMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("Le tas est vide.");
        }
        return heap.get(0);
    }

    /**
     * Retire et retourne l'élément minimum du tas en O(log n).
     *
     * @return l'élément minimum
     */
    public T deleteMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("Le tas est vide.");
        }
        T min = heap.get(0);
        int lastIndex = heap.size() - 1;
        T lastItem = heap.remove(lastIndex);

        if (!isEmpty()) {
            heap.set(0, lastItem);
            sink(0);
        }
        return min;
    }

    /**
     * Accès direct par indice (0 <= index < size()) en O(1) pour tirage uniforme.
     *
     * @param index position dans le tableau interne
     * @return l'élément à l'indice demandé
     */
    public T get(int index) {
        return heap.get(index);
    }

    /**
     * Fait remonter l'élément à l'indice k jusqu'à rétablir l'invariant du tas.
     */
    private void swim(int k) {
        while (k > 0) {
            int parent = (k - 1) / 2;
            if (compare(heap.get(k), heap.get(parent)) < 0) {
                swap(k, parent);
                k = parent;
            } else {
                break;
            }
        }
    }

    /**
     * Fait descendre l'élément à l'indice k jusqu'à rétablir l'invariant du tas.
     */
    private void sink(int k) {
        int n = heap.size();
        while (true) {
            int left = 2 * k + 1;
            if (left >= n) {
                break;
            }
            int smallest = left;
            int right = left + 1;
            if (right < n && compare(heap.get(right), heap.get(left)) < 0) {
                smallest = right;
            }
            if (compare(heap.get(smallest), heap.get(k)) < 0) {
                swap(k, smallest);
                k = smallest;
            } else {
                break;
            }
        }
    }

    /**
     * Échange deux éléments dans le tableau interne.
     */
    private void swap(int i, int j) {
        T temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }

    /**
     * Compare deux éléments selon le comparateur fourni ou leur ordre naturel.
     */
    @SuppressWarnings("unchecked")
    private int compare(T a, T b) {
        if (comparator != null) {
            return comparator.compare(a, b);
        }
        return ((Comparable<? super T>) a).compareTo(b);
    }
}
package pedigree;

import java.util.ArrayList;
import java.util.Comparator;

public class BinaryHeap<T> { // type generique pour stocker la generecite sim et Event
    private  ArrayList<T> heap ;  // creation de tableau generique avec redimentionenemt
    private  Comparator<T> comparator; // definir l'ordre de tas
    public BinaryHeap(Comparator<T> comparator) {
        this.comparator = comparator;
        this.heap = new ArrayList<>();
    }

    public void insert(T element) {}
    public T deleteMin() { return null ;}

    public T peek() { if(heap.isEmpty()) {
        return null;
        }
    return heap.get(0);}
    public T get(int index){ return heap.get(index); }
    public int size() { return heap.size();}
    public boolean isEmpty() { return heap.isEmpty(); }

}

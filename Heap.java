import java.util.ArrayList;

/**
 * Heap.java
 * Custom Binary Min-Heap used as the Priority Queue inside Dijkstra's algorithm.
 *
 * Why implement it manually?
 * → To prove understanding of HOW a priority queue achieves O(log n) operations
 *   rather than just calling java.util.PriorityQueue.
 *
 * Internal structure: ArrayList<DijkstraPair>
 *   Index of parent   = (i - 1) / 2
 *   Index of left child  = 2*i + 1
 *   Index of right child = 2*i + 2
 */
public class Heap {

    private ArrayList<Graph_M.DijkstraPair> data;

    public Heap() {
        data = new ArrayList<>();
    }

    // ───────────────────────────────────────────────────
    //  add(item)  –  O(log n)
    //  Place the new element at the end, then bubble it
    //  upward (upheapify) until the heap property is met.
    // ───────────────────────────────────────────────────
    public void add(Graph_M.DijkstraPair item) {
        data.add(item);
        upHeapify(data.size() - 1);
    }

    private void upHeapify(int ci) {
        int pi = (ci - 1) / 2;
        if (ci > 0 && isSmaller(data.get(ci), data.get(pi))) {
            swap(ci, pi);
            upHeapify(pi);
        }
    }

    // ───────────────────────────────────────────────────
    //  remove()  –  O(log n)
    //  Return the root (minimum cost element), move the
    //  last element to the root, then bubble it downward
    //  (downheapify) to restore the heap property.
    // ───────────────────────────────────────────────────
    public Graph_M.DijkstraPair remove() {
        if (isEmpty()) return null;

        Graph_M.DijkstraPair min = data.get(0);
        int last = data.size() - 1;

        // Move last element to root and remove the last position
        data.set(0, data.get(last));
        data.remove(last);

        downHeapify(0);
        return min;
    }

    private void downHeapify(int pi) {
        int left  = 2 * pi + 1;
        int right = 2 * pi + 2;
        int mini  = pi;

        if (left < data.size() && isSmaller(data.get(left), data.get(mini))) {
            mini = left;
        }
        if (right < data.size() && isSmaller(data.get(right), data.get(mini))) {
            mini = right;
        }

        if (mini != pi) {
            swap(mini, pi);
            downHeapify(mini);
        }
    }

    // ───────────────────────────────────────────────────
    //  Helper methods
    // ───────────────────────────────────────────────────
    private boolean isSmaller(Graph_M.DijkstraPair a, Graph_M.DijkstraPair b) {
        return a.cost < b.cost;
    }

    private void swap(int i, int j) {
        Graph_M.DijkstraPair temp = data.get(i);
        data.set(i, data.get(j));
        data.set(j, temp);
    }

    public boolean isEmpty() {
        return data.size() == 0;
    }

    public int size() {
        return data.size();
    }

    public Graph_M.DijkstraPair peek() {
        return isEmpty() ? null : data.get(0);
    }
}

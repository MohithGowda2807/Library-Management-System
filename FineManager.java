/**
 * PRIORITY QUEUE (MIN-HEAP) - Fine Management System
 * Syllabus: Unit-IV (Heap, Heap Construction, Priority Queue, Heap Sort)
 * 
 * Purpose: Manage overdue books with automatic priority based on days overdue
 * Implementation: Min-Heap (books with most overdue days at top)
 */
public class FineManager {
    
    private OverdueBook[] heap;
    private int size;
    private int capacity;
    
    /**
     * Inner class to represent an overdue book
     */
    public static class OverdueBook {
        int bookId;
        String title;
        String borrowerName;
        int daysOverdue;
        double fine;
        
        public OverdueBook(int bookId, String title, String borrowerName, int daysOverdue, double fine) {
            this.bookId = bookId;
            this.title = title;
            this.borrowerName = borrowerName;
            this.daysOverdue = daysOverdue;
            this.fine = fine;
        }
        
        @Override
        public String toString() {
            return String.format("ID:%d | %s | Borrower:%s | %d days | Fine:Rs.%.2f", 
                               bookId, title, borrowerName, daysOverdue, fine);
        }
    }
    
    public FineManager(int capacity) {
        this.capacity = capacity;
        this.heap = new OverdueBook[capacity];
        this.size = 0;
    }
    
    // Helper methods for heap operations
    private int parent(int i) { return (i - 1) / 2; }
    private int leftChild(int i) { return 2 * i + 1; }
    private int rightChild(int i) { return 2 * i + 2; }
    
    /**
     * Insert overdue book into priority queue
     * Time Complexity: O(log n) - heapify up
     */
    public boolean insert(OverdueBook book) {
        if (size >= capacity) {
            return false; // Heap full
        }
        
        // Insert at end
        heap[size] = book;
        size++;
        
        // Heapify up (min-heap: smaller daysOverdue goes up)
        heapifyUp(size - 1);
        return true;
    }
    
    /**
     * Heapify up - maintain min-heap property after insertion
     */
    private void heapifyUp(int index) {
        while (index > 0 && heap[parent(index)].daysOverdue > heap[index].daysOverdue) {
            // Swap with parent
            swap(index, parent(index));
            index = parent(index);
        }
    }
    
    /**
     * Extract book with minimum overdue days (most urgent)
     * Time Complexity: O(log n) - heapify down
     */
    public OverdueBook extractMin() {
        if (size == 0) {
            return null;
        }
        
        OverdueBook min = heap[0];
        
        // Move last element to root
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;
        
        // Heapify down
        if (size > 0) {
            heapifyDown(0);
        }
        
        return min;
    }
    
    /**
     * Heapify down - maintain min-heap property after deletion
     */
    private void heapifyDown(int index) {
        int smallest = index;
        int left = leftChild(index);
        int right = rightChild(index);
        
        // Find smallest among node and its children
        if (left < size && heap[left].daysOverdue < heap[smallest].daysOverdue) {
            smallest = left;
        }
        
        if (right < size && heap[right].daysOverdue < heap[smallest].daysOverdue) {
            smallest = right;
        }
        
        // If smallest is not current node, swap and recurse
        if (smallest != index) {
            swap(index, smallest);
            heapifyDown(smallest);
        }
    }
    
    /**
     * Swap two elements in heap
     */
    private void swap(int i, int j) {
        OverdueBook temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }
    
    /**
     * Peek at most urgent case without removing
     */
    public OverdueBook peek() {
        return size > 0 ? heap[0] : null;
    }
    
    /**
     * Get all overdue books in sorted order (HEAP SORT application)
     * Time Complexity: O(n log n)
     */
    public String displaySortedOverdue() {
        if (size == 0) {
            return "No overdue books.";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== OVERDUE BOOKS (SORTED BY URGENCY) ===\n");
        sb.append(String.format("Total Overdue: %d\n\n", size));
        
        // Create temporary copy for non-destructive display
        OverdueBook[] tempHeap = new OverdueBook[size];
        System.arraycopy(heap, 0, tempHeap, 0, size);
        int tempSize = size;
        
        // Extract all in sorted order (heap sort)
        int count = 1;
        while (tempSize > 0) {
            // Find and remove min
            OverdueBook min = tempHeap[0];
            sb.append(count++).append(". ").append(min).append("\n");
            
            // Move last to root
            tempHeap[0] = tempHeap[tempSize - 1];
            tempSize--;
            
            // Heapify down on temp
            heapifyDownTemp(tempHeap, 0, tempSize);
        }
        
        return sb.toString();
    }
    
    /**
     * Helper for non-destructive heapify
     */
    private void heapifyDownTemp(OverdueBook[] arr, int index, int heapSize) {
        int smallest = index;
        int left = 2 * index + 1;
        int right = 2 * index + 2;
        
        if (left < heapSize && arr[left].daysOverdue < arr[smallest].daysOverdue) {
            smallest = left;
        }
        
        if (right < heapSize && arr[right].daysOverdue < arr[smallest].daysOverdue) {
            smallest = right;
        }
        
        if (smallest != index) {
            OverdueBook temp = arr[index];
            arr[index] = arr[smallest];
            arr[smallest] = temp;
            heapifyDownTemp(arr, smallest, heapSize);
        }
    }
    
    /**
     * Display heap structure
     */
    public String displayHeapStructure() {
        if (size == 0) {
            return "Heap is empty.";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== MIN-HEAP STRUCTURE ===\n");
        
        int level = 0;
        int nodesInLevel = 1;
        int index = 0;
        
        while (index < size) {
            sb.append("Level ").append(level).append(": ");
            
            for (int i = 0; i < nodesInLevel && index < size; i++, index++) {
                sb.append("[").append(heap[index].daysOverdue).append(" days] ");
            }
            sb.append("\n");
            
            level++;
            nodesInLevel *= 2;
        }
        
        return sb.toString();
    }
    
    /**
     * Calculate total fines
     */
    public double getTotalFines() {
        double total = 0;
        for (int i = 0; i < size; i++) {
            total += heap[i].fine;
        }
        return total;
    }
    
    public int getSize() {
        return size;
    }
    
    public boolean isEmpty() {
        return size == 0;
    }
}

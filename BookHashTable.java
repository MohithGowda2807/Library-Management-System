import java.util.LinkedList;

/**
 * HASH TABLE - Category-based Book Indexing
 * Syllabus: Unit-V (Hashing, Open Hashing, Collision Resolution)
 * 
 * Purpose: Fast O(1) lookup of books by category
 * Collision Resolution: Separate Chaining (Open Hashing)
 */
public class BookHashTable {
    
    private static final int TABLE_SIZE = 10;
    private LinkedList<Book>[] table;
    private int size;
    
    @SuppressWarnings("unchecked")
    public BookHashTable() {
        table = new LinkedList[TABLE_SIZE];
        for (int i = 0; i < TABLE_SIZE; i++) {
            table[i] = new LinkedList<>();
        }
        size = 0;
    }
    
    /**
     * Hash function - converts category string to table index
     * Uses division method: hash(key) = key % TABLE_SIZE
     */
    private int hash(String category) {
        if (category == null) category = "General";
        return Math.abs(category.hashCode()) % TABLE_SIZE;
    }
    
    /**
     * Insert book into hash table by category
     * Time Complexity: O(1) average case
     */
    public void insert(Book book) {
        int index = hash(book.category);
        
        // Check for duplicate
        for (Book b : table[index]) {
            if (b.bookId == book.bookId) {
                return; // Already exists
            }
        }
        
        table[index].add(book);
        size++;
    }
    
    /**
     * Remove book from hash table
     * Time Complexity: O(1) average case
     */
    public boolean remove(int bookId, String category) {
        int index = hash(category);
        
        for (Book book : table[index]) {
            if (book.bookId == bookId) {
                table[index].remove(book);
                size--;
                return true;
            }
        }
        return false;
    }
    
    /**
     * Get all books in a specific category
     * Time Complexity: O(1) to find bucket, O(k) to return k books
     */
    public LinkedList<Book> getBooksByCategory(String category) {
        int index = hash(category);
        return new LinkedList<>(table[index]);
    }
    
    /**
     * Display hash table structure (for demonstration)
     */
    public String displayHashTable() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== HASH TABLE STRUCTURE ===\n");
        sb.append("Size: ").append(size).append("\n");
        sb.append("Load Factor: ").append(String.format("%.2f", (double)size/TABLE_SIZE)).append("\n\n");
        
        for (int i = 0; i < TABLE_SIZE; i++) {
            sb.append("Bucket [").append(i).append("]: ");
            if (table[i].isEmpty()) {
                sb.append("Empty\n");
            } else {
                sb.append(table[i].size()).append(" books\n");
                for (Book book : table[i]) {
                    sb.append("  -> ID:").append(book.bookId)
                      .append(" | ").append(book.title)
                      .append(" | ").append(book.category)
                      .append("\n");
                }
            }
        }
        return sb.toString();
    }
    
    /**
     * Get all unique categories
     */
    public LinkedList<String> getAllCategories() {
        LinkedList<String> categories = new LinkedList<>();
        
        for (int i = 0; i < TABLE_SIZE; i++) {
            for (Book book : table[i]) {
                if (!categories.contains(book.category)) {
                    categories.add(book.category);
                }
            }
        }
        return categories;
    }
    
    /**
     * Get statistics about hash table performance
     */
    public String getStatistics() {
        int emptyBuckets = 0;
        int maxChainLength = 0;
        int totalCollisions = 0;
        
        for (int i = 0; i < TABLE_SIZE; i++) {
            int bucketSize = table[i].size();
            if (bucketSize == 0) {
                emptyBuckets++;
            } else if (bucketSize > 1) {
                totalCollisions += (bucketSize - 1);
            }
            maxChainLength = Math.max(maxChainLength, bucketSize);
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== HASH TABLE STATISTICS ===\n");
        sb.append("Total Books: ").append(size).append("\n");
        sb.append("Table Size: ").append(TABLE_SIZE).append("\n");
        sb.append("Load Factor: ").append(String.format("%.2f", (double)size/TABLE_SIZE)).append("\n");
        sb.append("Empty Buckets: ").append(emptyBuckets).append("\n");
        sb.append("Max Chain Length: ").append(maxChainLength).append("\n");
        sb.append("Total Collisions: ").append(totalCollisions).append("\n");
        
        return sb.toString();
    }
    
    public int getSize() {
        return size;
    }
}

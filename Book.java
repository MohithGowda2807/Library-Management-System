import java.time.LocalDate;

public class Book {
    int bookId;
    String title;
    String author;
    String category;  // NEW: For hash table categorization

    int totalCopies;
    int availableCopies;
    int issueCount;

    // NEW: Borrower tracking
    String currentBorrower;
    LocalDate issueDate;
    LocalDate dueDate;
    
    Book next;   // Singly Linked List pointer
    Book prev;   // NEW: For Doubly Linked List (browsing history)

    // Constructor with category
    public Book(int bookId, String title, String author, String category, int copies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.totalCopies = copies;
        this.availableCopies = copies;
        this.issueCount = 0;
        this.next = null;
        this.prev = null;
        this.currentBorrower = null;
        this.issueDate = null;
        this.dueDate = null;
    }
    
    // Backward compatibility constructor
    public Book(int bookId, String title, String author, int copies) {
        this(bookId, title, author, "General", copies);
    }
    
    // Calculate fine for overdue books (Rs. 5 per day)
    public double calculateFine() {
        if (dueDate == null || LocalDate.now().isBefore(dueDate)) {
            return 0.0;
        }
        long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now());
        return daysOverdue * 5.0; // Rs. 5 per day
    }
    
    // Check if book is overdue
    public boolean isOverdue() {
        return dueDate != null && LocalDate.now().isAfter(dueDate);
    }
    
    // Get days overdue
    public int getDaysOverdue() {
        if (!isOverdue()) return 0;
        return (int) java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }
}

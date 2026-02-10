import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Member class - Represents a library member
 */
public class Member {
    int memberId;
    String name;
    String email;
    String phone;
    LocalDate registrationDate;
    
    // Borrowing tracking
    List<Integer> currentBorrowedBooks; // Book IDs
    List<Integer> borrowingHistory;     // All books ever borrowed
    double totalFinesPaid;
    double pendingFines;
    
    public Member(int memberId, String name, String email, String phone) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.registrationDate = LocalDate.now();
        this.currentBorrowedBooks = new ArrayList<>();
        this.borrowingHistory = new ArrayList<>();
        this.totalFinesPaid = 0.0;
        this.pendingFines = 0.0;
    }
    
    public void borrowBook(int bookId) {
        if (!currentBorrowedBooks.contains(bookId)) {
            currentBorrowedBooks.add(bookId);
            borrowingHistory.add(bookId);
        }
    }
    
    public void returnBook(int bookId) {
        currentBorrowedBooks.remove(Integer.valueOf(bookId));
    }
    
    public int getCurrentBorrowedCount() {
        return currentBorrowedBooks.size();
    }
    
    public boolean hasBorrowed(int bookId) {
        return currentBorrowedBooks.contains(bookId);
    }
    
    public void addFine(double amount) {
        this.pendingFines += amount;
    }
    
    public void payFine(double amount) {
        this.pendingFines -= amount;
        this.totalFinesPaid += amount;
        if (this.pendingFines < 0) {
            this.pendingFines = 0;
        }
    }
}

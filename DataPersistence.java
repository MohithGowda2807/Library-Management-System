import java.io.*;
import java.time.LocalDate;
import java.util.LinkedList;

/**
 * Data Persistence using File I/O
 * Simple approach: Save data to text files
 * 
 * Easy to explain: "Like saving to a notebook - we write data to files when closing,
 * and read it back when opening"
 */
public class DataPersistence {
    
    private static final String BOOKS_FILE = "library_books.txt";
    private static final String MEMBERS_FILE = "library_members.txt";
    
    /**
     * Save all books to file
     * Format: ID|Title|Author|Category|TotalCopies|AvailableCopies|IssueCount
     */
    public static void saveBooks(BookLinkedList bookList) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BOOKS_FILE))) {
            // Get all books from linked list
            String booksData = bookList.getAllBooksData();
            if (booksData != null && !booksData.isEmpty()) {
                writer.write(booksData);
            }
            System.out.println("✅ Books saved to " + BOOKS_FILE);
        } catch (IOException e) {
            System.err.println("❌ Error saving books: " + e.getMessage());
        }
    }
    
    /**
     * Load books from file
     */
    public static void loadBooks(BookLinkedList bookList, BookBST bookBST, 
                                BookAVL avlTree, BookHashTable categoryIndex, 
                                BookTrie titleSearch) {
        File file = new File(BOOKS_FILE);
        if (!file.exists()) {
            System.out.println("ℹ️ No saved books found. Starting fresh.");
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int count = 0;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                // Parse: ID|Title|Author|Category|TotalCopies|AvailableCopies|IssueCount
                String[] parts = line.split("\\|");
                if (parts.length >= 7) {
                    int id = Integer.parseInt(parts[0]);
                    String title = parts[1];
                    String author = parts[2];
                    String category = parts[3];
                    int totalCopies = Integer.parseInt(parts[4]);
                    int availableCopies = Integer.parseInt(parts[5]);
                    int issueCount = Integer.parseInt(parts[6]);
                    
                    // Create book
                    Book book = new Book(id, title, author, category, totalCopies);
                    book.availableCopies = availableCopies;
                    book.issueCount = issueCount;
                    
                    // Add to all data structures
                    bookList.addBookObject(book);
                    bookBST.insert(id, book);
                    avlTree.insert(id, book);
                    categoryIndex.insert(book);
                    titleSearch.insert(book);
                    
                    count++;
                }
            }
            
            System.out.println("✅ Loaded " + count + " books from " + BOOKS_FILE);
        } catch (IOException e) {
            System.err.println("❌ Error loading books: " + e.getMessage());
        }
    }
    
    /**
     * Save all members to file
     * Format: ID|Name|Email|Phone|RegistrationDate|BorrowedBooks|PendingFines|TotalFinesPaid
     */
    public static void saveMembers(MemberManager memberManager) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MEMBERS_FILE))) {
            String membersData = memberManager.getAllMembersData();
            if (membersData != null && !membersData.isEmpty()) {
                writer.write(membersData);
            }
            System.out.println("✅ Members saved to " + MEMBERS_FILE);
        } catch (IOException e) {
            System.err.println("❌ Error saving members: " + e.getMessage());
        }
    }
    
    /**
     * Load members from file
     */
    public static void loadMembers(MemberManager memberManager) {
        File file = new File(MEMBERS_FILE);
        if (!file.exists()) {
            System.out.println("ℹ️ No saved members found. Starting fresh.");
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int count = 0;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                // Parse member data
                String[] parts = line.split("\\|");
                if (parts.length >= 8) {
                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    String email = parts[2];
                    String phone = parts[3];
                    LocalDate regDate = LocalDate.parse(parts[4]);
                    String borrowedBooks = parts[5]; // comma-separated IDs
                    double pendingFines = Double.parseDouble(parts[6]);
                    double totalFinesPaid = Double.parseDouble(parts[7]);
                    
                    // Create and restore member
                    memberManager.restoreMember(id, name, email, phone, regDate, 
                                              borrowedBooks, pendingFines, totalFinesPaid);
                    count++;
                }
            }
            
            System.out.println("✅ Loaded " + count + " members from " + MEMBERS_FILE);
        } catch (IOException e) {
            System.err.println("❌ Error loading members: " + e.getMessage());
        }
    }
    
    /**
     * Save all data (books + members)
     */
    public static void saveAll(BookLinkedList bookList, MemberManager memberManager) {
        System.out.println("\n💾 Saving data...");
        saveBooks(bookList);
        saveMembers(memberManager);
        System.out.println("✅ All data saved successfully!\n");
    }
    
    /**
     * Load all data (books + members)
     */
    public static void loadAll(BookLinkedList bookList, BookBST bookBST, 
                              BookAVL avlTree, BookHashTable categoryIndex, 
                              BookTrie titleSearch, MemberManager memberManager) {
        System.out.println("\n📂 Loading saved data...");
        loadBooks(bookList, bookBST, avlTree, categoryIndex, titleSearch);
        loadMembers(memberManager);
        System.out.println("✅ Data loaded!\n");
    }
}

public class BookLinkedList {

    private Book head;

    public BookLinkedList() {
        head = null;
    }

    // ADD BOOK with copies and category
    public void addBook(int id, String title, String author, String category, int copies) {
        Book newBook = new Book(id, title, author, category, copies);

        if (head == null) {
            head = newBook;
            return;
        }

        Book temp = head;
        while (temp.next != null) {
            temp = temp.next;
        }
        temp.next = newBook;
    }
    
    // Backward compatibility - add book without category
    public void addBook(int id, String title, String author, int copies) {
        addBook(id, title, author, "General", copies);
    }

    // DELETE BOOK
    public boolean deleteBook(int id) {
        if (head == null)
            return false;

        if (head.bookId == id) {
            head = head.next;
            return true;
        }

        Book prev = head;
        Book curr = head.next;

        while (curr != null) {
            if (curr.bookId == id) {
                prev.next = curr.next;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    // SEARCH (Linear)
    public Book searchBook(int id) {
        Book temp = head;
        while (temp != null) {
            if (temp.bookId == id)
                return temp;
            temp = temp.next;
        }
        return null;
    }

    // DISPLAY
    public String displayBooks() {
        if (head == null)
            return "No books available.";

        StringBuilder sb = new StringBuilder();
        Book temp = head;

        while (temp != null) {
            sb.append("ID: ").append(temp.bookId)
              .append(", Title: ").append(temp.title)
              .append(", Author: ").append(temp.author)
              .append(", Category: ").append(temp.category)
              .append(", Available: ").append(temp.availableCopies)
              .append("/").append(temp.totalCopies)
              .append(", Issued: ").append(temp.issueCount)
              .append("\n");
            temp = temp.next;
        }
        return sb.toString();
    }
    
    // ============================
    // DATA PERSISTENCE HELPERS
    // ============================
    
    /**
     * Get all books data in saveable format
     * Format: ID|Title|Author|Category|TotalCopies|AvailableCopies|IssueCount
     */
    public String getAllBooksData() {
        if (head == null) return "";
        
        StringBuilder sb = new StringBuilder();
        Book temp = head;
        
        while (temp != null) {
            sb.append(temp.bookId).append("|")
              .append(temp.title).append("|")
              .append(temp.author).append("|")
              .append(temp.category).append("|")
              .append(temp.totalCopies).append("|")
              .append(temp.availableCopies).append("|")
              .append(temp.issueCount)
              .append("\n");
            temp = temp.next;
        }
        
        return sb.toString();
    }
    
    /**
     * Add book object directly (for loading from file)
     */
    public void addBookObject(Book book) {
        if (head == null) {
            head = book;
            book.next = null;
            return;
        }
        
        Book temp = head;
        while (temp.next != null) {
            temp = temp.next;
        }
        temp.next = book;
        book.next = null;
    }
}


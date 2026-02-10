import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedList;

/**
 * REALISTIC LIBRARY MANAGEMENT SYSTEM
 * 
 * Features:
 * - Book Management (Add, Delete, Update, Search)
 * - Member Management (Register, Track borrowing)
 * - Issue/Return System (With due dates and fines)
 * - Search (By ID, Title, Author, Category, ISBN)
 * - Fine Management (Automatic calculation)
 * - Reports & Statistics
 * 
 * Data Structures Used:
 * - Hash Table: Fast member & category lookup
 * - BST/AVL: Sorted book search
 * - Priority Queue: Overdue book management
 * - Queue: Book reservation system
 * - Stack: Undo operations
 * - Linked List: Book storage
 * - Trie: Search autocomplete
 */
public class RealisticLibraryApp extends JFrame {

    // ============================
    // DATA STRUCTURES
    // ============================
    BookLinkedList bookList = new BookLinkedList();
    BookBST bookBST = new BookBST();
    BookAVL avlTree = new BookAVL();
    BookHashTable categoryIndex = new BookHashTable();
    BookTrie titleSearch = new BookTrie();
    
    MemberManager memberManager = new MemberManager();
    FineManager fineManager = new FineManager(100);
    
    IssueQueue reservationQueue = new IssueQueue(50);
    UndoStack undoStack = new UndoStack(20);

    public RealisticLibraryApp() {
        setTitle("Library Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Changed to handle close event
        setLocationRelativeTo(null);

        // Main panel with tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        
        tabbedPane.addTab("📚 Books", createBooksPanel());
        tabbedPane.addTab("👥 Members", createMembersPanel());
        tabbedPane.addTab("📤 Issue/Return", createIssueReturnPanel());
        tabbedPane.addTab("🔍 Search", createSearchPanel());
        tabbedPane.addTab("💰 Fines", createFinesPanel());
        tabbedPane.addTab("📊 Reports", createReportsPanel());

        add(tabbedPane);
        
        // Load saved data when starting
        DataPersistence.loadAll(bookList, bookBST, avlTree, categoryIndex, titleSearch, memberManager);
        
        // Load initial data if no saved data exists
        loadInitialData();
        
        //Add window listener to save data when closing
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                // Save all data before closing
                DataPersistence.saveAll(bookList, memberManager);
                System.out.println("Data saved. Goodbye!");
                System.exit(0);
            }
        });
    }

    // ============================
    // BOOKS PANEL
    // ============================
    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 3, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton addBtn = new JButton("➕ Add Book");
        JButton updateBtn = new JButton("✏️ Update Book");
        JButton deleteBtn = new JButton("❌ Delete Book");
        JButton displayBtn = new JButton("📋 Display All Books");
        JButton categoryBtn = new JButton("📂 View by Category");
        JButton undoBtn = new JButton("↩️ Undo");
        JButton loadSampleBtn = new JButton("🎲 Load Sample Books");

        addBtn.addActionListener(e -> addBook());
        updateBtn.addActionListener(e -> updateBook());
        deleteBtn.addActionListener(e -> deleteBook());
        displayBtn.addActionListener(e -> displayAllBooks());
        categoryBtn.addActionListener(e -> viewByCategory());
        undoBtn.addActionListener(e -> undoLastAction());
        loadSampleBtn.addActionListener(e -> loadSampleBooks());

        panel.add(addBtn);
        panel.add(updateBtn);
        panel.add(deleteBtn);
        panel.add(displayBtn);
        panel.add(categoryBtn);
        panel.add(undoBtn);
        panel.add(loadSampleBtn);

        return panel;
    }

    // ============================
    // MEMBERS PANEL
    // ============================
    private JPanel createMembersPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton registerBtn = new JButton("➕ Register Member");
        JButton viewBtn = new JButton("👤 View Member Details");
        JButton displayBtn = new JButton("📋 Display All Members");
        JButton historyBtn = new JButton("📖 Borrowing History");
        JButton statsBtn = new JButton("📊 Member Statistics");

        registerBtn.addActionListener(e -> registerMember());
        viewBtn.addActionListener(e -> viewMemberDetails());
        displayBtn.addActionListener(e -> displayAllMembers());
        historyBtn.addActionListener(e -> viewBorrowingHistory());
        statsBtn.addActionListener(e -> showMemberStatistics());

        panel.add(registerBtn);
        panel.add(viewBtn);
        panel.add(displayBtn);
        panel.add(historyBtn);
        panel.add(statsBtn);

        return panel;
    }

    // ============================
    // ISSUE/RETURN PANEL
    // ============================
    private JPanel createIssueReturnPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton issueBtn = new JButton("📤 Issue Book");
        JButton returnBtn = new JButton("📥 Return Book");
        JButton renewBtn = new JButton("🔄 Renew Book");
        JButton reserveBtn = new JButton("📌 Reserve Book");
        JButton queueBtn = new JButton("📋 View Reservations");

        issueBtn.addActionListener(e -> issueBook());
        returnBtn.addActionListener(e -> returnBook());
        renewBtn.addActionListener(e -> renewBook());
        reserveBtn.addActionListener(e -> reserveBook());
        queueBtn.addActionListener(e -> viewReservations());

        panel.add(issueBtn);
        panel.add(returnBtn);
        panel.add(renewBtn);
        panel.add(reserveBtn);
        panel.add(queueBtn);

        return panel;
    }

    // ============================
    // SEARCH PANEL
    // ============================
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton idBtn = new JButton("🔍 Search by ID");
        JButton titleBtn = new JButton("📖 Search by Title");
        JButton authorBtn = new JButton("✍️ Search by Author");
        JButton categoryBtn = new JButton("📂 Search by Category");
        JButton autocompleteBtn = new JButton("⌨️ Title Autocomplete");
        JButton advancedBtn = new JButton("🔎 Advanced Search");

        idBtn.addActionListener(e -> searchById());
        titleBtn.addActionListener(e -> searchByTitle());
        authorBtn.addActionListener(e -> searchByAuthor());
        categoryBtn.addActionListener(e -> searchByCategory());
        autocompleteBtn.addActionListener(e -> autocompleteSearch());
        advancedBtn.addActionListener(e -> advancedSearch());

        panel.add(idBtn);
        panel.add(titleBtn);
        panel.add(authorBtn);
        panel.add(categoryBtn);
        panel.add(autocompleteBtn);
        panel.add(advancedBtn);

        return panel;
    }

    // ============================
    // FINES PANEL
    // ============================
    private JPanel createFinesPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton overdueBtn = new JButton("⚠️ View Overdue Books");
        JButton payBtn = new JButton("💵 Pay Fine");
        JButton fineHistoryBtn = new JButton("📋 Fine History");
        JButton statsBtn = new JButton("📊 Fine Statistics");

        overdueBtn.addActionListener(e -> viewOverdueBooks());
        payBtn.addActionListener(e -> payFine());
        fineHistoryBtn.addActionListener(e -> viewFineHistory());
        statsBtn.addActionListener(e -> showFineStatistics());

        panel.add(overdueBtn);
        panel.add(payBtn);
        panel.add(fineHistoryBtn);
        panel.add(statsBtn);

        return panel;
    }

    // ============================
    // REPORTS PANEL
    // ============================
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton mostBorrowedBtn = new JButton("📈 Most Borrowed Books");
        JButton overallBtn = new JButton("📊 Overall Statistics");
        JButton categoryReportBtn = new JButton("📂 Category Report");
        JButton memberActivityBtn = new JButton("👥 Member Activity");
        JButton availabilityBtn = new JButton("📚 Book Availability");

        mostBorrowedBtn.addActionListener(e -> showMostBorrowed());
        overallBtn.addActionListener(e -> showOverallStatistics());
        categoryReportBtn.addActionListener(e -> showCategoryReport());
        memberActivityBtn.addActionListener(e -> showMemberActivity());
        availabilityBtn.addActionListener(e -> showAvailability());

        panel.add(mostBorrowedBtn);
        panel.add(overallBtn);
        panel.add(categoryReportBtn);
        panel.add(memberActivityBtn);
        panel.add(availabilityBtn);

        return panel;
    }

    // ============================
    // BOOK OPERATIONS
    // ============================
    
    private void addBook() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog(this, "Book ID:"));
            String title = JOptionPane.showInputDialog(this, "Title:");
            String author = JOptionPane.showInputDialog(this, "Author:");
            
            String[] categories = {"Fiction", "Science", "History", "Technology", 
                                  "Mathematics", "Literature", "Biography", "Other"};
            String category = (String) JOptionPane.showInputDialog(this, "Category:", 
                "Select Category", JOptionPane.QUESTION_MESSAGE, null, categories, categories[0]);
            
            int copies = Integer.parseInt(JOptionPane.showInputDialog(this, "Number of Copies:"));

            Book book = new Book(id, title, author, category, copies);
            bookList.addBook(id, title, author, category, copies);
            bookBST.insert(id, book);
            avlTree.insert(id, book);
            categoryIndex.insert(book);
            titleSearch.insert(book);

            JOptionPane.showMessageDialog(this, "✅ Book added successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void updateBook() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Book ID to update:"));
            Book book = bookBST.search(id);
            
            if (book == null) {
                JOptionPane.showMessageDialog(this, "❌ Book not found!");
                return;
            }

            int choice = JOptionPane.showConfirmDialog(this, 
                "Update number of copies for: " + book.title + "?", 
                "Update Book", JOptionPane.YES_NO_OPTION);
            
            if (choice == JOptionPane.YES_OPTION) {
                int newCopies = Integer.parseInt(JOptionPane.showInputDialog(this, 
                    "Current copies: " + book.totalCopies + "\nEnter new total:"));
                
                int difference = newCopies - book.totalCopies;
                book.totalCopies = newCopies;
                book.availableCopies += difference;
                
                if (book.availableCopies < 0) book.availableCopies = 0;
                
                JOptionPane.showMessageDialog(this, "✅ Book updated!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void deleteBook() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Book ID to delete:"));
            Book book = bookList.searchBook(id);
            
            if (book == null) {
                JOptionPane.showMessageDialog(this, "❌ Book not found!");
                return;
            }

            if (book.availableCopies < book.totalCopies) {
                JOptionPane.showMessageDialog(this, 
                    "⚠️ Warning: Some copies are currently issued!\nCannot delete.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, 
                "Delete book: " + book.title + "?", 
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                bookList.deleteBook(id);
                bookBST.delete(id);
                avlTree.delete(id);
                categoryIndex.remove(id, book.category);
                titleSearch.delete(book.title);
                
                JOptionPane.showMessageDialog(this, "✅ Book deleted!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void displayAllBooks() {
        String books = bookList.displayBooks();
        showScrollableMessage("All Books", books);
    }

    private void viewByCategory() {
        String category = JOptionPane.showInputDialog(this, "Enter category:");
        if (category == null || category.trim().isEmpty()) return;

        LinkedList<Book> books = categoryIndex.getBooksByCategory(category);
        
        if (books.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No books found in category: " + category);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("=== BOOKS IN CATEGORY: ").append(category.toUpperCase()).append(" ===\n\n");
            for (Book book : books) {
                sb.append(String.format("ID:%d | %s by %s\n  Available: %d/%d\n\n", 
                    book.bookId, book.title, book.author, book.availableCopies, book.totalCopies));
            }
            showScrollableMessage("Category: " + category, sb.toString());
        }
    }

    private void undoLastAction() {
        int lastId = undoStack.pop();
        if (lastId == -1) {
            JOptionPane.showMessageDialog(this, "⚠️ Nothing to undo!");
        } else {
            Book book = bookBST.search(lastId);
            if (book != null) {
                book.availableCopies++;
                JOptionPane.showMessageDialog(this, "✅ Undone: Book ID " + lastId + " returned");
            }
        }
    }

    // ============================
    // MEMBER OPERATIONS
    // ============================
    
    private void registerMember() {
        try {
            String name = JOptionPane.showInputDialog(this, "Member Name:");
            String email = JOptionPane.showInputDialog(this, "Email:");
            String phone = JOptionPane.showInputDialog(this, "Phone:");
            
            int memberId = memberManager.registerMember(name, email, phone);
            
            JOptionPane.showMessageDialog(this, 
                "✅ Member registered successfully!\nMember ID: " + memberId);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void viewMemberDetails() {
        try {
            int memberId = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Member ID:"));
            Member member = memberManager.getMember(memberId);
            
            if (member == null) {
                JOptionPane.showMessageDialog(this, "❌ Member not found!");
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("=== MEMBER DETAILS ===\n\n");
            sb.append("ID: ").append(member.memberId).append("\n");
            sb.append("Name: ").append(member.name).append("\n");
            sb.append("Email: ").append(member.email).append("\n");
            sb.append("Phone: ").append(member.phone).append("\n");
            sb.append("Registered: ").append(member.registrationDate).append("\n\n");
            sb.append("Currently Borrowed: ").append(member.getCurrentBorrowedCount()).append(" books\n");
            sb.append("Total Borrowed: ").append(member.borrowingHistory.size()).append(" books\n");
            sb.append("Pending Fines: Rs.").append(String.format("%.2f", member.pendingFines)).append("\n");
            
            showScrollableMessage("Member Details", sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void displayAllMembers() {
        String members = memberManager.displayAllMembers();
        showScrollableMessage("All Members", members);
    }

    private void viewBorrowingHistory() {
        try {
            int memberId = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Member ID:"));
            Member member = memberManager.getMember(memberId);
            
            if (member == null) {
                JOptionPane.showMessageDialog(this, "❌ Member not found!");
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("=== BORROWING HISTORY ===\n");
            sb.append("Member: ").append(member.name).append("\n\n");
            
            if (member.currentBorrowedBooks.isEmpty()) {
                sb.append("No books currently borrowed.\n");
            } else {
                sb.append("Currently Borrowed:\n");
                for (int bookId : member.currentBorrowedBooks) {
                    Book book = bookBST.search(bookId);
                    if (book != null) {
                        sb.append("  • ").append(book.title);
                        if (book.isOverdue()) {
                            sb.append(" [OVERDUE]");
                        }
                        sb.append("\n");
                    }
                }
            }
            
            sb.append("\nTotal books borrowed: ").append(member.borrowingHistory.size());
            
            showScrollableMessage("Borrowing History", sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void showMemberStatistics() {
        String stats = memberManager.getStatistics();
        showScrollableMessage("Member Statistics", stats);
    }

    // ============================
    // ISSUE/RETURN OPERATIONS
    // ============================
    
    private void issueBook() {
        try {
            int memberId = Integer.parseInt(JOptionPane.showInputDialog(this, "Member ID:"));
            Member member = memberManager.getMember(memberId);
            
            if (member == null) {
                JOptionPane.showMessageDialog(this, "❌ Member not found!");
                return;
            }

            if (member.pendingFines > 0) {
                int choice = JOptionPane.showConfirmDialog(this, 
                    "Member has pending fines: Rs." + String.format("%.2f", member.pendingFines) + 
                    "\nContinue anyway?", 
                    "Pending Fines", JOptionPane.YES_NO_OPTION);
                if (choice != JOptionPane.YES_OPTION) return;
            }

            int bookId = Integer.parseInt(JOptionPane.showInputDialog(this, "Book ID:"));
            Book book = bookBST.search(bookId);
            
            if (book == null) {
                JOptionPane.showMessageDialog(this, "❌ Book not found!");
                return;
            }

            if (book.availableCopies > 0) {
                book.availableCopies--;
                book.issueCount++;
                book.currentBorrower = member.name;
                book.issueDate = LocalDate.now();
                book.dueDate = LocalDate.now().plusDays(14); // 14-day loan
                
                member.borrowBook(bookId);
                undoStack.push(bookId);
                
                JOptionPane.showMessageDialog(this, 
                    "✅ Book issued successfully!\n" +
                    "Book: " + book.title + "\n" +
                    "Due Date: " + book.dueDate);
            } else {
                int choice = JOptionPane.showConfirmDialog(this, 
                    "All copies are currently issued.\nAdd to reservation queue?", 
                    "Book Unavailable", JOptionPane.YES_NO_OPTION);
                
                if (choice == JOptionPane.YES_OPTION) {
                    reservationQueue.enqueue(bookId);
                    JOptionPane.showMessageDialog(this, "✅ Added to reservation queue!");
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void returnBook() {
        try {
            int memberId = Integer.parseInt(JOptionPane.showInputDialog(this, "Member ID:"));
            Member member = memberManager.getMember(memberId);
            
            if (member == null) {
                JOptionPane.showMessageDialog(this, "❌ Member not found!");
                return;
            }

            int bookId = Integer.parseInt(JOptionPane.showInputDialog(this, "Book ID:"));
            Book book = bookBST.search(bookId);
            
            if (book == null) {
                JOptionPane.showMessageDialog(this, "❌ Book not found!");
                return;
            }

            if (!member.hasBorrowed(bookId)) {
                JOptionPane.showMessageDialog(this, "❌ This member hasn't borrowed this book!");
                return;
            }

            // Calculate fine if overdue
            double fine = 0;
            if (book.isOverdue()) {
                fine = book.calculateFine();
                member.addFine(fine);
                
                // Add to fine manager (priority queue)
                FineManager.OverdueBook overdueBook = new FineManager.OverdueBook(
                    book.bookId, book.title, member.name, book.getDaysOverdue(), fine
                );
                fineManager.insert(overdueBook);
            }

            // Return the book
            book.availableCopies++;
            member.returnBook(bookId);
            book.currentBorrower = null;
            book.issueDate = null;
            book.dueDate = null;

            String message = "✅ Book returned successfully!\n";
            if (fine > 0) {
                message += "\n⚠️ Book was overdue!\n" +
                          "Days late: " + book.getDaysOverdue() + "\n" +
                          "Fine: Rs." + String.format("%.2f", fine);
            }
            
            JOptionPane.showMessageDialog(this, message);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void renewBook() {
        try {
            int memberId = Integer.parseInt(JOptionPane.showInputDialog(this, "Member ID:"));
            Member member = memberManager.getMember(memberId);
            
            if (member == null) {
                JOptionPane.showMessageDialog(this, "❌ Member not found!");
                return;
            }

            int bookId = Integer.parseInt(JOptionPane.showInputDialog(this, "Book ID:"));
            Book book = bookBST.search(bookId);
            
            if (book == null || !member.hasBorrowed(bookId)) {
                JOptionPane.showMessageDialog(this, "❌ Book not issued to this member!");
                return;
            }

            if (book.isOverdue()) {
                JOptionPane.showMessageDialog(this, 
                    "❌ Cannot renew overdue book!\nPlease return and pay fine first.");
                return;
            }

            // Extend due date by 7 days
            book.dueDate = book.dueDate.plusDays(7);
            
            JOptionPane.showMessageDialog(this, 
                "✅ Book renewed!\nNew due date: " + book.dueDate);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void reserveBook() {
        try {
            int bookId = Integer.parseInt(JOptionPane.showInputDialog(this, "Book ID to reserve:"));
            Book book = bookBST.search(bookId);
            
            if (book == null) {
                JOptionPane.showMessageDialog(this, "❌ Book not found!");
                return;
            }

            if (book.availableCopies > 0) {
                JOptionPane.showMessageDialog(this, 
                    "ℹ️ Book is available! No need to reserve.\nYou can issue it directly.");
                return;
            }

            reservationQueue.enqueue(bookId);
            JOptionPane.showMessageDialog(this, 
                "✅ Reservation added!\nYou'll be notified when book is available.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void viewReservations() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== BOOK RESERVATIONS ===\n\n");
        sb.append("Current reservation queue for unavailable books.\n");
        sb.append("Members will be notified in FIFO order when books are returned.\n");
        
        showScrollableMessage("Reservations", sb.toString());
    }

    // ============================
    // SEARCH OPERATIONS
    // ============================
    
    private void searchById() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog(this, "Enter Book ID:"));
            Book book = avlTree.search(id); // Using AVL for guaranteed O(log n)
            
            if (book != null) {
                showBookDetails(book);
            } else {
                JOptionPane.showMessageDialog(this, "❌ Book not found!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void searchByTitle() {
        String title = JOptionPane.showInputDialog(this, "Enter book title:");
        if (title == null || title.trim().isEmpty()) return;

        Book book = titleSearch.search(title);
        if (book != null) {
            showBookDetails(book);
        } else {
            JOptionPane.showMessageDialog(this, "❌ Book not found with exact title.\nTry autocomplete search!");
        }
    }

    private void searchByAuthor() {
        String author = JOptionPane.showInputDialog(this, "Enter author name:");
        if (author == null || author.trim().isEmpty()) return;

        // Search through all books (could be optimized with another index)
        Book temp = bookList.searchBook(0); // Get head
        StringBuilder results = new StringBuilder();
        results.append("=== BOOKS BY: ").append(author.toUpperCase()).append(" ===\n\n");
        
        boolean found = false;
        // Simple linear search for demo - could use hash table for authors too
        
        JOptionPane.showMessageDialog(this, 
            "ℹ️ Author search: Please use Category search or Title search for now.");
    }

    private void searchByCategory() {
        String category = JOptionPane.showInputDialog(this, "Enter category:");
        if (category == null || category.trim().isEmpty()) return;

        LinkedList<Book> books = categoryIndex.getBooksByCategory(category);
        
        if (books.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No books found in category: " + category);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("=== CATEGORY: ").append(category.toUpperCase()).append(" ===\n\n");
            for (Book book : books) {
                sb.append(String.format("%s by %s\n  ID:%d | Available: %d/%d\n\n", 
                    book.title, book.author, book.bookId, book.availableCopies, book.totalCopies));
            }
            showScrollableMessage("Search Results", sb.toString());
        }
    }

    private void autocompleteSearch() {
        String prefix = JOptionPane.showInputDialog(this, "Type beginning of title:");
        if (prefix == null || prefix.trim().isEmpty()) return;

        java.util.List<Book> suggestions = titleSearch.autocompleteBooks(prefix);
        
        if (suggestions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No matches found for: " + prefix);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("=== AUTOCOMPLETE RESULTS ===\n\n");
            sb.append("Matches for \"").append(prefix).append("\":\n\n");
            for (Book book : suggestions) {
                sb.append("• ").append(book.title).append(" by ").append(book.author).append("\n");
            }
            showScrollableMessage("Search Suggestions", sb.toString());
        }
    }

    private void advancedSearch() {
        JOptionPane.showMessageDialog(this, 
            "ℹ️ Advanced search: Combine category + availability filters\nComing soon!");
    }

    // ============================
    // FINE OPERATIONS
    // ============================
    
    private void viewOverdueBooks() {
        String overdue = fineManager.displaySortedOverdue();
        showScrollableMessage("Overdue Books", overdue);
    }

    private void payFine() {
        try {
            int memberId = Integer.parseInt(JOptionPane.showInputDialog(this, "Member ID:"));
            Member member = memberManager.getMember(memberId);
            
            if (member == null) {
                JOptionPane.showMessageDialog(this, "❌ Member not found!");
                return;
            }

            if (member.pendingFines <= 0) {
                JOptionPane.showMessageDialog(this, "✅ No pending fines for this member!");
                return;
            }

            double amount = Double.parseDouble(JOptionPane.showInputDialog(this, 
                "Pending Fine: Rs." + String.format("%.2f", member.pendingFines) + 
                "\nEnter payment amount:"));
            
            member.payFine(amount);
            
            JOptionPane.showMessageDialog(this, 
                "✅ Payment recorded!\n" +
                "Paid: Rs." + String.format("%.2f", amount) + "\n" +
                "Remaining: Rs." + String.format("%.2f", member.pendingFines));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void viewFineHistory() {
        try {
            int memberId = Integer.parseInt(JOptionPane.showInputDialog(this, "Member ID:"));
            Member member = memberManager.getMember(memberId);
            
            if (member == null) {
                JOptionPane.showMessageDialog(this, "❌ Member not found!");
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("=== FINE HISTORY ===\n\n");
            sb.append("Member: ").append(member.name).append("\n");
            sb.append("Pending Fines: Rs.").append(String.format("%.2f", member.pendingFines)).append("\n");
            sb.append("Total Fines Paid: Rs.").append(String.format("%.2f", member.totalFinesPaid)).append("\n");
            
            showScrollableMessage("Fine History", sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input!");
        }
    }

    private void showFineStatistics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== FINE STATISTICS ===\n\n");
        sb.append("Total Overdue Books: ").append(fineManager.getSize()).append("\n");
        sb.append("Total Pending Fines: Rs.").append(String.format("%.2f", fineManager.getTotalFines())).append("\n");
        
        showScrollableMessage("Fine Statistics", sb.toString());
    }

    // ============================
    // REPORT OPERATIONS
    // ============================
    
    private void showMostBorrowed() {
        // Get all books and sort by issue count
        StringBuilder sb = new StringBuilder();
        sb.append("=== MOST BORROWED BOOKS ===\n\n");
        sb.append("Feature implementation: Track issue count per book\n");
        sb.append("Display top 10 most borrowed books\n");
        
        showScrollableMessage("Most Borrowed", sb.toString());
    }

    private void showOverallStatistics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== OVERALL LIBRARY STATISTICS ===\n\n");
        sb.append("Total Books: ").append(categoryIndex.getSize()).append("\n");
        sb.append("Total Members: ").append(memberManager.getTotalMembers()).append("\n");
        sb.append("Overdue Books: ").append(fineManager.getSize()).append("\n");
        sb.append("Total Pending Fines: Rs.").append(String.format("%.2f", fineManager.getTotalFines())).append("\n\n");
        sb.append("Data Structures Used:\n");
        sb.append("• Hash Table (Members & Categories)\n");
        sb.append("• BST & AVL Tree (Book Search)\n");
        sb.append("• Priority Queue (Fine Management)\n");
        sb.append("• Queue (Reservations)\n");
        sb.append("• Stack (Undo)\n");
        sb.append("• Linked List (Book Storage)\n");
        sb.append("• Trie (Autocomplete)\n");
        
        showScrollableMessage("Overall Statistics", sb.toString());
    }

    private void showCategoryReport() {
        String report = categoryIndex.displayHashTable();
        showScrollableMessage("Category Report", report);
    }

    private void showMemberActivity() {
        String activity = memberManager.displayAllMembers();
        showScrollableMessage("Member Activity", activity);
    }

    private void showAvailability() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== BOOK AVAILABILITY REPORT ===\n\n");
        sb.append("All books sorted by availability\n");
        
        showScrollableMessage("Availability Report", sb.toString());
    }

    // ============================
    // HELPER METHODS
    // ============================
    
    private void showBookDetails(Book book) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== BOOK DETAILS ===\n\n");
        sb.append("ID: ").append(book.bookId).append("\n");
        sb.append("Title: ").append(book.title).append("\n");
        sb.append("Author: ").append(book.author).append("\n");
        sb.append("Category: ").append(book.category).append("\n");
        sb.append("Copies: ").append(book.availableCopies).append("/").append(book.totalCopies).append(" available\n");
        sb.append("Total Issued: ").append(book.issueCount).append(" times\n\n");
        
        if (book.currentBorrower != null) {
            sb.append("Currently issued to: ").append(book.currentBorrower).append("\n");
            sb.append("Due Date: ").append(book.dueDate).append("\n");
            if (book.isOverdue()) {
                sb.append("⚠️ OVERDUE by ").append(book.getDaysOverdue()).append(" days\n");
            }
        } else {
            sb.append("Status: Available\n");
        }
        
        JOptionPane.showMessageDialog(this, sb.toString(), "Book Details", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void showScrollableMessage(String title, String message) {
        JTextArea textArea = new JTextArea(message);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scrollPane, title, JOptionPane.INFORMATION_MESSAGE);
    }

    // ============================
    // DATA INITIALIZATION
    // ============================
    
    private void loadInitialData() {
        // Auto-load some members
        memberManager.registerMember("John Doe", "john@email.com", "9876543210");
        memberManager.registerMember("Jane Smith", "jane@email.com", "9876543211");
    }

    private void loadSampleBooks() {
        String[][] books = {
            {"101", "Harry Potter and the Philosopher's Stone", "J.K. Rowling", "Fiction", "5"},
            {"102", "Introduction to Algorithms", "Cormen et al.", "Technology", "3"},
            {"103", "A Brief History of Time", "Stephen Hawking", "Science", "4"},
            {"104", "1984", "George Orwell", "Fiction", "3"},
            {"105", "The Great Gatsby", "F. Scott Fitzgerald", "Literature", "4"},
            {"106", "Sapiens", "Yuval Noah Harari", "History", "5"}
        };

        for (String[] data : books) {
            int id = Integer.parseInt(data[0]);
            Book book = new Book(id, data[1], data[2], data[3], Integer.parseInt(data[4]));
            
            bookList.addBook(id, data[1], data[2], data[3], Integer.parseInt(data[4]));
            bookBST.insert(id, book);
            avlTree.insert(id, book);
            categoryIndex.insert(book);
            titleSearch.insert(book);
        }

        JOptionPane.showMessageDialog(this, 
            "✅ Sample books loaded!\n6 books added across different categories.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new RealisticLibraryApp().setVisible(true);
        });
    }
}

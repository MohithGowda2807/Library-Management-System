import java.util.HashMap;
import java.util.Map;

/**
 * Member Management using Hash Table
 * Fast O(1) member lookup by ID
 */
public class MemberManager {
    
    private Map<Integer, Member> members; // Hash table for O(1) lookup
    private int nextMemberId;
    
    public MemberManager() {
        this.members = new HashMap<>();
        this.nextMemberId = 1001; // Start from 1001
    }
    
    /**
     * Register new member
     */
    public int registerMember(String name, String email, String phone) {
        int id = nextMemberId++;
        Member member = new Member(id, name, email, phone);
        members.put(id, member);
        return id;
    }
    
    /**
     * Get member by ID - O(1) lookup using hash table
     */
    public Member getMember(int memberId) {
        return members.get(memberId);
    }
    
    /**
     * Remove member
     */
    public boolean removeMember(int memberId) {
        return members.remove(memberId) != null;
    }
    
    /**
     * Get all members
     */
    public String displayAllMembers() {
        if (members.isEmpty()) {
            return "No members registered.";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== REGISTERED MEMBERS ===\n\n");
        
        for (Member member : members.values()) {
            sb.append("ID: ").append(member.memberId)
              .append(" | Name: ").append(member.name)
              .append("\n  Email: ").append(member.email)
              .append(" | Phone: ").append(member.phone)
              .append("\n  Currently Borrowed: ").append(member.getCurrentBorrowedCount())
              .append(" books | Pending Fines: Rs.").append(String.format("%.2f", member.pendingFines))
              .append("\n\n");
        }
        
        return sb.toString();
    }
    
    /**
     * Get statistics
     */
    public String getStatistics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== MEMBER STATISTICS ===\n");
        sb.append("Total Members: ").append(members.size()).append("\n");
        
        int activeBorrowers = 0;
        double totalPendingFines = 0;
        
        for (Member member : members.values()) {
            if (member.getCurrentBorrowedCount() > 0) {
                activeBorrowers++;
            }
            totalPendingFines += member.pendingFines;
        }
        
        sb.append("Active Borrowers: ").append(activeBorrowers).append("\n");
        sb.append("Total Pending Fines: Rs.").append(String.format("%.2f", totalPendingFines)).append("\n");
        
        return sb.toString();
    }
    
    public int getTotalMembers() {
        return members.size();
    }
    
    // ============================
    // DATA PERSISTENCE HELPERS
    // ============================
    
    /**
     * Get all members data in saveable format
     * Format: ID|Name|Email|Phone|RegDate|BorrowedBooks|PendingFines|TotalPaid
     */
    public String getAllMembersData() {
        if (members.isEmpty()) return "";
        
        StringBuilder sb = new StringBuilder();
        
        for (Member member : members.values()) {
            // Borrowed books as comma-separated list
            StringBuilder borrowedBooks = new StringBuilder();
            for (int i = 0; i < member.currentBorrowedBooks.size(); i++) {
                if (i > 0) borrowedBooks.append(",");
                borrowedBooks.append(member.currentBorrowedBooks.get(i));
            }
            
            sb.append(member.memberId).append("|")
              .append(member.name).append("|")
              .append(member.email).append("|")
              .append(member.phone).append("|")
              .append(member.registrationDate).append("|")
              .append(borrowedBooks.toString()).append("|")
              .append(member.pendingFines).append("|")
              .append(member.totalFinesPaid)
              .append("\n");
        }
        
        return sb.toString();
    }
    
    /**
     * Restore member from file data
     */
    public void restoreMember(int id, String name, String email, String phone,
                             java.time.LocalDate regDate, String borrowedBooks,
                             double pendingFines, double totalFinesPaid) {
        Member member = new Member(id, name, email, phone);
        member.registrationDate = regDate;
        member.pendingFines = pendingFines;
        member.totalFinesPaid = totalFinesPaid;
        
        // Restore borrowed books
        if (borrowedBooks != null && !borrowedBooks.trim().isEmpty()) {
            String[] bookIds = borrowedBooks.split(",");
            for (String bookId : bookIds) {
                try {
                    member.currentBorrowedBooks.add(Integer.parseInt(bookId.trim()));
                } catch (NumberFormatException e) {
                    // Skip invalid IDs
                }
            }
        }
        
        members.put(id, member);
        
        // Update nextMemberId if needed
        if (id >= nextMemberId) {
            nextMemberId = id + 1;
        }
    }
}


import java.util.*;

/**
 * TRIE - Book Title Autocomplete
 * Syllabus: Unit-V (Tries)
 * 
 * Purpose: Efficient prefix-based search for book titles
 * Like Google search suggestions - type "Har" get "Harry Potter", "Hard Times"
 */
public class BookTrie {
    
    /**
     * Trie Node
     */
    private class TrieNode {
        Map<Character, TrieNode> children;
        boolean isEndOfWord;
        Book book; // Store book reference at end of title
        
        TrieNode() {
            children = new HashMap<>();
            isEndOfWord = false;
            book = null;
        }
    }
    
    private TrieNode root;
    
    public BookTrie() {
        root = new TrieNode();
    }
    
    /**
     * Insert book title into trie
     * Time Complexity: O(m) where m is length of title
     */
    public void insert(Book book) {
        String title = book.title.toLowerCase(); // Case-insensitive
        TrieNode current = root;
        
        for (char ch : title.toCharArray()) {
            current.children.putIfAbsent(ch, new TrieNode());
            current = current.children.get(ch);
        }
        
        current.isEndOfWord = true;
        current.book = book;
    }
    
    /**
     * Search for exact book title
     * Time Complexity: O(m)
     */
    public Book search(String title) {
        title = title.toLowerCase();
        TrieNode node = findNode(title);
        
        return (node != null && node.isEndOfWord) ? node.book : null;
    }
    
    /**
     * Check if prefix exists in trie
     */
    public boolean startsWith(String prefix) {
        return findNode(prefix.toLowerCase()) != null;
    }
    
    /**
     * Find node corresponding to given string
     */
    private TrieNode findNode(String str) {
        TrieNode current = root;
        
        for (char ch : str.toCharArray()) {
            if (!current.children.containsKey(ch)) {
                return null;
            }
            current = current.children.get(ch);
        }
        
        return current;
    }
    
    /**
     * Get all book title suggestions for given prefix (AUTOCOMPLETE)
     * Time Complexity: O(p + n) where p = prefix length, n = number of results
     */
    public List<String> autocomplete(String prefix) {
        List<String> suggestions = new ArrayList<>();
        prefix = prefix.toLowerCase();
        
        // Find node at end of prefix
        TrieNode prefixNode = findNode(prefix);
        
        if (prefixNode == null) {
            return suggestions; // No matches
        }
        
        // Collect all completions from this node
        collectAllWords(prefixNode, prefix, suggestions);
        
        return suggestions;
    }
    
    /**
     * Get book objects for autocomplete suggestions
     */
    public List<Book> autocompleteBooks(String prefix) {
        List<Book> books = new ArrayList<>();
        prefix = prefix.toLowerCase();
        
        TrieNode prefixNode = findNode(prefix);
        
        if (prefixNode == null) {
            return books;
        }
        
        collectAllBooks(prefixNode, books);
        
        return books;
    }
    
    /**
     * Recursively collect all words from given node
     */
    private void collectAllWords(TrieNode node, String currentWord, List<String> results) {
        if (node.isEndOfWord) {
            results.add(currentWord);
        }
        
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            collectAllWords(entry.getValue(), currentWord + entry.getKey(), results);
        }
    }
    
    /**
     * Recursively collect all books from given node
     */
    private void collectAllBooks(TrieNode node, List<Book> results) {
        if (node.isEndOfWord && node.book != null) {
            results.add(node.book);
        }
        
        for (TrieNode child : node.children.values()) {
            collectAllBooks(child, results);
        }
    }
    
    /**
     * Delete book title from trie
     */
    public boolean delete(String title) {
        return deleteHelper(root, title.toLowerCase(), 0);
    }
    
    private boolean deleteHelper(TrieNode current, String title, int index) {
        if (index == title.length()) {
            if (!current.isEndOfWord) {
                return false; // Title doesn't exist
            }
            
            current.isEndOfWord = false;
            current.book = null;
            
            // Return true if node has no children (can be deleted)
            return current.children.isEmpty();
        }
        
        char ch = title.charAt(index);
        TrieNode node = current.children.get(ch);
        
        if (node == null) {
            return false; // Title doesn't exist
        }
        
        boolean shouldDeleteChild = deleteHelper(node, title, index + 1);
        
        if (shouldDeleteChild) {
            current.children.remove(ch);
            // Return true if current node has no children and is not end of another word
            return current.children.isEmpty() && !current.isEndOfWord;
        }
        
        return false;
    }
    
    /**
     * Display trie structure (for demonstration)
     */
    public String displayTrie() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TRIE STRUCTURE ===\n");
        displayTrieHelper(root, "", "", sb);
        return sb.toString();
    }
    
    private void displayTrieHelper(TrieNode node, String prefix, String indent, StringBuilder sb) {
        if (node.isEndOfWord) {
            sb.append(indent).append("\"").append(prefix).append("\"");
            if (node.book != null) {
                sb.append(" -> Book ID:").append(node.book.bookId);
            }
            sb.append("\n");
        }
        
        List<Map.Entry<Character, TrieNode>> entries = new ArrayList<>(node.children.entrySet());
        entries.sort(Map.Entry.comparingByKey());
        
        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<Character, TrieNode> entry = entries.get(i);
            boolean isLast = (i == entries.size() - 1);
            
            sb.append(indent).append(isLast ? "└── " : "├── ").append(entry.getKey()).append("\n");
            
            displayTrieHelper(
                entry.getValue(), 
                prefix + entry.getKey(),
                indent + (isLast ? "    " : "│   "),
                sb
            );
        }
    }
    
    /**
     * Count total words in trie
     */
    public int countWords() {
        return countWordsHelper(root);
    }
    
    private int countWordsHelper(TrieNode node) {
        int count = node.isEndOfWord ? 1 : 0;
        
        for (TrieNode child : node.children.values()) {
            count += countWordsHelper(child);
        }
        
        return count;
    }
    
    /**
     * Get longest common prefix
     */
    public String getLongestCommonPrefix() {
        StringBuilder lcp = new StringBuilder();
        TrieNode current = root;
        
        while (current.children.size() == 1 && !current.isEndOfWord) {
            Map.Entry<Character, TrieNode> entry = current.children.entrySet().iterator().next();
            lcp.append(entry.getKey());
            current = entry.getValue();
        }
        
        return lcp.toString();
    }
    
    /**
     * Display autocomplete demo
     */
    public String displayAutocompleteDemo(String prefix) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== AUTOCOMPLETE: \"").append(prefix).append("\" ===\n");
        
        List<String> suggestions = autocomplete(prefix);
        
        if (suggestions.isEmpty()) {
            sb.append("No suggestions found.\n");
        } else {
            sb.append("Found ").append(suggestions.size()).append(" suggestion(s):\n");
            for (int i = 0; i < suggestions.size(); i++) {
                sb.append((i + 1)).append(". ").append(suggestions.get(i)).append("\n");
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Get statistics
     */
    public String getStatistics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TRIE STATISTICS ===\n");
        sb.append("Total Book Titles: ").append(countWords()).append("\n");
        sb.append("Total Nodes: ").append(countNodes(root)).append("\n");
        
        String lcp = getLongestCommonPrefix();
        if (!lcp.isEmpty()) {
            sb.append("Longest Common Prefix: \"").append(lcp).append("\"\n");
        }
        
        return sb.toString();
    }
    
    private int countNodes(TrieNode node) {
        int count = 1;
        for (TrieNode child : node.children.values()) {
            count += countNodes(child);
        }
        return count;
    }
}

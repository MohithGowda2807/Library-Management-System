/**
 * AVL TREE - Self-Balancing Book Index
 * Syllabus: Unit-V (Balanced Trees, AVL Trees)
 * 
 * Purpose: Guaranteed O(log n) search even with sequential insertions
 * Advantage over BST: Automatic balancing prevents degeneration to linked list
 */
public class BookAVL {
    
    /**
     * AVL Node with height field
     */
    class AVLNode {
        int bookId;
        Book bookRef;
        int height;
        AVLNode left;
        AVLNode right;
        
        AVLNode(int bookId, Book bookRef) {
            this.bookId = bookId;
            this.bookRef = bookRef;
            this.height = 1; // New node is initially at height 1
            this.left = null;
            this.right = null;
        }
    }
    
    private AVLNode root;
    
    /**
     * Get height of node
     */
    private int height(AVLNode node) {
        return (node == null) ? 0 : node.height;
    }
    
    /**
     * Get balance factor of node
     * Balance Factor = height(left subtree) - height(right subtree)
     * AVL property: |balance factor| <= 1
     */
    private int getBalance(AVLNode node) {
        return (node == null) ? 0 : height(node.left) - height(node.right);
    }
    
    /**
     * Update height of node
     */
    private void updateHeight(AVLNode node) {
        if (node != null) {
            node.height = 1 + Math.max(height(node.left), height(node.right));
        }
    }
    
    /**
     * Right rotation
     *       y                               x
     *      / \     Right Rotation          / \
     *     x   T3   – – – – – – – >        T1  y
     *    / \       < - - - - - - -           / \
     *   T1  T2     Left Rotation            T2  T3
     */
    private AVLNode rotateRight(AVLNode y) {
        AVLNode x = y.left;
        AVLNode T2 = x.right;
        
        // Perform rotation
        x.right = y;
        y.left = T2;
        
        // Update heights
        updateHeight(y);
        updateHeight(x);
        
        return x; // New root
    }
    
    /**
     * Left rotation
     */
    private AVLNode rotateLeft(AVLNode x) {
        AVLNode y = x.right;
        AVLNode T2 = y.left;
        
        // Perform rotation
        y.left = x;
        x.right = T2;
        
        // Update heights
        updateHeight(x);
        updateHeight(y);
        
        return y; // New root
    }
    
    /**
     * Insert book into AVL tree
     * Automatically rebalances after insertion
     */
    public void insert(int bookId, Book bookRef) {
        root = insertHelper(root, bookId, bookRef);
    }
    
    private AVLNode insertHelper(AVLNode node, int bookId, Book bookRef) {
        // 1. Perform normal BST insertion
        if (node == null) {
            return new AVLNode(bookId, bookRef);
        }
        
        if (bookId < node.bookId) {
            node.left = insertHelper(node.left, bookId, bookRef);
        } else if (bookId > node.bookId) {
            node.right = insertHelper(node.right, bookId, bookRef);
        } else {
            return node; // Duplicate key not allowed
        }
        
        // 2. Update height of current node
        updateHeight(node);
        
        // 3. Get balance factor
        int balance = getBalance(node);
        
        // 4. If unbalanced, there are 4 cases:
        
        // Left-Left Case
        if (balance > 1 && bookId < node.left.bookId) {
            return rotateRight(node);
        }
        
        // Right-Right Case
        if (balance < -1 && bookId > node.right.bookId) {
            return rotateLeft(node);
        }
        
        // Left-Right Case
        if (balance > 1 && bookId > node.left.bookId) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        
        // Right-Left Case
        if (balance < -1 && bookId < node.right.bookId) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        
        return node; // Return unchanged node
    }
    
    /**
     * Search for book in AVL tree
     * Time Complexity: O(log n) guaranteed
     */
    public Book search(int bookId) {
        AVLNode node = searchHelper(root, bookId);
        return (node != null) ? node.bookRef : null;
    }
    
    private AVLNode searchHelper(AVLNode node, int bookId) {
        if (node == null || node.bookId == bookId) {
            return node;
        }
        
        if (bookId < node.bookId) {
            return searchHelper(node.left, bookId);
        } else {
            return searchHelper(node.right, bookId);
        }
    }
    
    /**
     * Delete book from AVL tree
     * Automatically rebalances after deletion
     */
    public void delete(int bookId) {
        root = deleteHelper(root, bookId);
    }
    
    private AVLNode deleteHelper(AVLNode node, int bookId) {
        // 1. Perform normal BST deletion
        if (node == null) {
            return null;
        }
        
        if (bookId < node.bookId) {
            node.left = deleteHelper(node.left, bookId);
        } else if (bookId > node.bookId) {
            node.right = deleteHelper(node.right, bookId);
        } else {
            // Node to be deleted found
            
            // Case 1: Node with only one child or no child
            if (node.left == null) {
                return node.right;
            } else if (node.right == null) {
                return node.left;
            }
            
            // Case 2: Node with two children
            // Get inorder successor (smallest in right subtree)
            AVLNode successor = getMinNode(node.right);
            node.bookId = successor.bookId;
            node.bookRef = successor.bookRef;
            node.right = deleteHelper(node.right, successor.bookId);
        }
        
        // 2. Update height
        updateHeight(node);
        
        // 3. Get balance factor
        int balance = getBalance(node);
        
        // 4. Rebalance if needed (4 cases)
        
        // Left-Left Case
        if (balance > 1 && getBalance(node.left) >= 0) {
            return rotateRight(node);
        }
        
        // Left-Right Case
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        
        // Right-Right Case
        if (balance < -1 && getBalance(node.right) <= 0) {
            return rotateLeft(node);
        }
        
        // Right-Left Case
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        
        return node;
    }
    
    /**
     * Get node with minimum value (leftmost node)
     */
    private AVLNode getMinNode(AVLNode node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }
    
    /**
     * Inorder traversal (sorted order)
     */
    public String inorderTraversal() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== AVL TREE - INORDER TRAVERSAL (Sorted) ===\n");
        inorderHelper(root, sb);
        return sb.toString();
    }
    
    private void inorderHelper(AVLNode node, StringBuilder sb) {
        if (node != null) {
            inorderHelper(node.left, sb);
            sb.append("ID:").append(node.bookId)
              .append(" | ").append(node.bookRef.title)
              .append(" | Height:").append(node.height)
              .append(" | Balance:").append(getBalance(node))
              .append("\n");
            inorderHelper(node.right, sb);
        }
    }
    
    /**
     * Display AVL tree structure with balance factors
     */
    public String displayTreeStructure() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== AVL TREE STRUCTURE ===\n");
        displayHelper(root, "", true, sb);
        return sb.toString();
    }
    
    private void displayHelper(AVLNode node, String prefix, boolean isTail, StringBuilder sb) {
        if (node != null) {
            sb.append(prefix).append(isTail ? "└── " : "├── ");
            sb.append("[").append(node.bookId).append("]");
            sb.append(" h:").append(node.height);
            sb.append(" bf:").append(getBalance(node));
            sb.append("\n");
            
            if (node.left != null || node.right != null) {
                if (node.left != null) {
                    displayHelper(node.left, prefix + (isTail ? "    " : "│   "), false, sb);
                }
                if (node.right != null) {
                    displayHelper(node.right, prefix + (isTail ? "    " : "│   "), true, sb);
                }
            }
        }
    }
    
    /**
     * Check if tree is balanced (for verification)
     */
    public boolean isBalanced() {
        return isBalancedHelper(root);
    }
    
    private boolean isBalancedHelper(AVLNode node) {
        if (node == null) {
            return true;
        }
        
        int balance = Math.abs(getBalance(node));
        if (balance > 1) {
            return false;
        }
        
        return isBalancedHelper(node.left) && isBalancedHelper(node.right);
    }
    
    /**
     * Get tree statistics
     */
    public String getStatistics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== AVL TREE STATISTICS ===\n");
        sb.append("Height: ").append(height(root)).append("\n");
        sb.append("Total Nodes: ").append(countNodes(root)).append("\n");
        sb.append("Is Balanced: ").append(isBalanced() ? "Yes" : "No").append("\n");
        
        return sb.toString();
    }
    
    private int countNodes(AVLNode node) {
        if (node == null) return 0;
        return 1 + countNodes(node.left) + countNodes(node.right);
    }
}

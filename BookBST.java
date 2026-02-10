public class BookBST {

    class Node {
        int bookId;
        Book bookRef;
        Node left, right;

        Node(int bookId, Book bookRef) {
            this.bookId = bookId;
            this.bookRef = bookRef;
        }
    }

    private Node root;

    public void insert(int bookId, Book bookRef) {
        root = insertRec(root, bookId, bookRef);
    }

    private Node insertRec(Node root, int bookId, Book bookRef) {
        if (root == null)
            return new Node(bookId, bookRef);

        if (bookId < root.bookId)
            root.left = insertRec(root.left, bookId, bookRef);
        else if (bookId > root.bookId)
            root.right = insertRec(root.right, bookId, bookRef);

        return root;
    }

    public Book search(int bookId) {
        Node n = searchRec(root, bookId);
        return (n == null) ? null : n.bookRef;
    }

    private Node searchRec(Node root, int bookId) {
        if (root == null || root.bookId == bookId)
            return root;

        if (bookId < root.bookId)
            return searchRec(root.left, bookId);

        return searchRec(root.right, bookId);
    }

    // ============================
    // DELETE FROM BST (CRITICAL FIX)
    // ============================
    public void delete(int bookId) {
        root = deleteRec(root, bookId);
    }

    private Node deleteRec(Node root, int bookId) {
        if (root == null)
            return null;

        if (bookId < root.bookId)
            root.left = deleteRec(root.left, bookId);
        else if (bookId > root.bookId)
            root.right = deleteRec(root.right, bookId);
        else {
            // one or zero child
            if (root.left == null)
                return root.right;
            if (root.right == null)
                return root.left;

            // two children: inorder successor
            Node succ = minValueNode(root.right);
            root.bookId = succ.bookId;
            root.bookRef = succ.bookRef;
            root.right = deleteRec(root.right, succ.bookId);
        }
        return root;
    }

    private Node minValueNode(Node node) {
        while (node.left != null)
            node = node.left;
        return node;
    }
}

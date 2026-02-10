public class UndoStack {

    private int[] stack;
    private int top;

    public UndoStack(int capacity) {
        stack = new int[capacity];
        top = -1;
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == stack.length - 1;
    }

    public void push(int bookId) {
        if (!isFull()) {
            stack[++top] = bookId;
        }
    }

    public int pop() {
        if (isEmpty())
            return -1;

        return stack[top--];
    }
}

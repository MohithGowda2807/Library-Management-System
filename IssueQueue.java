// Simple Queue implementation using array
public class IssueQueue {

    private int[] queue;
    private int front, rear, size;

    public IssueQueue(int capacity) {
        queue = new int[capacity];
        front = 0;
        rear = -1;
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == queue.length;
    }

    public void enqueue(int bookId) {
        if (isFull())
            return;

        rear = (rear + 1) % queue.length;
        queue[rear] = bookId;
        size++;
    }

    public int dequeue() {
        if (isEmpty())
            return -1;

        int val = queue[front];
        front = (front + 1) % queue.length;
        size--;
        return val;
    }
}

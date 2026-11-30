// Custom linked queue. No Java Queue, LinkedList, or other collection is used.
public class CustomerQueue {
    private Node front;
    private Node rear;
    private int size;

    public void enqueue(Customer customer) {
        Node newNode = new Node(customer);
        if (isEmpty()) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    public Customer dequeue() {
        if (isEmpty()) return null;
        Customer removed = front.data;
        front = front.next;
        size--;
        if (front == null) rear = null;
        return removed;
    }

    public Customer peek()  {
        return isEmpty() ? null : front.data;
    }

    public boolean isEmpty()  {
        return front == null;
    }
    public int size()  {
        return size;
    }

    public boolean removeByTicket(String ticket) {
        if (isEmpty()) return false;

        Node current = front;
        Node previous = null;

        while (current != null) {
            if (current.data.getTicketNumber().equalsIgnoreCase(ticket)) {
                if (previous == null) front = current.next;
                else previous.next = current.next;

                if (current == rear) rear = previous;
                size--;
                if (front == null) rear = null;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public Customer findByTicket(String ticket) {
        Node current = front;
        while (current != null) {
            if (current.data.getTicketNumber().equalsIgnoreCase(ticket)) return current.data;
            current = current.next;
        }
        return null;
    }

    public Customer findByName(String name) {
        Node current = front;
        while (current != null) {
            if (current.data.getName().equalsIgnoreCase(name)) return current.data;
            current = current.next;
        }
        return null;
    }

    // Removes and returns the first waiting customer whose name matches.
    public Customer removeByName(String name) {
        if (isEmpty()) return null;

        Node current = front;
        Node previous = null;

        while (current != null) {
            if (current.data.getName().equalsIgnoreCase(name)) {
                if (previous == null) front = current.next;
                else previous.next = current.next;

                if (current == rear) rear = previous;
                size--;
                if (front == null) rear = null;
                return current.data;
            }
            previous = current;
            current = current.next;
        }
        return null;
    }

    public String toDisplayString() {
        if (isEmpty()) return "(empty)";
        StringBuilder result = new StringBuilder();
        Node current = front;
        while (current != null) {
            result.append(current.data.toString());
            if (current.next != null) result.append("\n");
            current = current.next;
        }
        return result.toString();
    }

    public Node getFrontNode()  {
        return front;
    }
}

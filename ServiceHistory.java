// Custom singly linked list for completed and cancelled customer records.
public class ServiceHistory {
    private Node head;
    private int size;

    public void add(Customer customer) {
        Node newNode = new Node(customer);
        if (head == null) {
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null) current = current.next;
            current.next = newNode;
        }
        size++;
    }

    public Customer findByTicket(String ticket) {
        Node current = head;
        while (current != null) {
            if (current.data.getTicketNumber().equalsIgnoreCase(ticket)) return current.data;
            current = current.next;
        }
        return null;
    }


    public Customer findByName(String name) {
        Node current = head;
        while (current != null) {
            if (current.data.getName().equalsIgnoreCase(name)) return current.data;
            current = current.next;
        }
        return null;
    }

    public String toDisplayString() {
        if (head == null) return "(no service history)";
        StringBuilder result = new StringBuilder();
        Node current = head;
        while (current != null) {
            result.append(current.data.toString());
            if ("Completed".equals(current.data.getStatus())) {
                result.append(" | Duration: ").append(current.data.getServiceDurationSeconds()).append(" sec");
            }
            if (current.next != null) result.append("\n");
            current = current.next;
        }
        return result.toString();
    }

    public int size()  {
        return size;
    }
}

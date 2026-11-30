// A node stores one Customer and a reference to the next node.
public class Node {
    Customer data;
    Node next;

    public Node(Customer data) {
        this.data = data;
        this.next = null;
    }
}

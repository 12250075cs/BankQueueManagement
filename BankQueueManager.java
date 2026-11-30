// This class controls customer registration, queues, tellers, and service history.
public class BankQueueManager {
    private final CustomerQueue vipQueue = new CustomerQueue();
    private final CustomerQueue normalQueue = new CustomerQueue();
    private final ServiceHistory history = new ServiceHistory();
    private final Teller[] tellers = {
        new Teller("Teller 1"), new Teller("Teller 2"), new Teller("Teller 3")
    };
    private int ticketCounter = 1;

    public Customer registerCustomer(String name, String service, Customer.Priority priority) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        String prefix = priority == Customer.Priority.VIP ? "V" : "N";
        String ticket = prefix + String.format("%03d", ticketCounter++);
        Customer customer = new Customer(ticket, name.trim(), service, priority);
        if (priority == Customer.Priority.VIP) vipQueue.enqueue(customer);
        else normalQueue.enqueue(customer);
        return customer;
    }

    // VIP customers are selected first. FIFO is preserved inside each priority queue.
    public Customer callNextCustomer() {
        Teller available = getAvailableTeller();
        if (available == null) return null;

        Customer next = !vipQueue.isEmpty() ? vipQueue.dequeue() : normalQueue.dequeue();
        if (next == null) return null;

        next.startService(available.getName());
        available.assign(next);
        return next;
    }

    public Customer completeService(String tellerName) {
        Teller teller = findTeller(tellerName);
        if (teller == null || teller.isAvailable()) return null;
        Customer customer = teller.release();
        customer.completeService();
        history.add(customer);
        return customer;
    }

    // Cancels the first waiting customer matching either a ticket number or a name.
    // Ticket numbers are checked first; names are matched case-insensitively.
    public boolean cancelWaitingCustomer(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) return false;
        String value = identifier.trim();

        Customer customer = vipQueue.findByTicket(value);
        if (customer != null) {
            vipQueue.removeByTicket(value);
        } else {
            customer = normalQueue.findByTicket(value);
            if (customer != null) normalQueue.removeByTicket(value);
        }

        // If no ticket matched, try the customer's name in VIP then Normal.
        if (customer == null) customer = vipQueue.removeByName(value);
        if (customer == null) customer = normalQueue.removeByName(value);

        if (customer == null) return false;
        customer.cancel();
        history.add(customer);
        return true;
    }

    public Customer searchActiveCustomer(String ticket) {
        Customer found = vipQueue.findByTicket(ticket);
        if (found != null) return found;
        found = normalQueue.findByTicket(ticket);
        if (found != null) return found;
        for (Teller teller : tellers) {
            Customer current = teller.getCurrentCustomer();
            if (current != null && current.getTicketNumber().equalsIgnoreCase(ticket)) return current;
        }
        return null;
    }

    public Customer searchHistory(String ticket)  {
        return history.findByTicket(ticket);
    }

    // Search by name in waiting queues, teller counters, and service history.
    public Customer searchCustomerByName(String name) {
        if (name == null || name.trim().isEmpty()) return null;
        String searchName = name.trim();
        Customer found = vipQueue.findByName(searchName);
        if (found != null) return found;
        found = normalQueue.findByName(searchName);
        if (found != null) return found;
        for (Teller teller : tellers) {
            Customer current = teller.getCurrentCustomer();
            if (current != null && current.getName().equalsIgnoreCase(searchName)) return current;
        }
        return history.findByName(searchName);
    }

    public Teller getAvailableTeller() {
        for (Teller teller : tellers) if (teller.isAvailable()) return teller;
        return null;
    }

    public Teller findTeller(String name) {
        for (Teller teller : tellers)
            if (teller.getName().equalsIgnoreCase(name)) return teller;
        return null;
    }

    public int getWaitingCount()  {
        return vipQueue.size() + normalQueue.size();
    }

    public String getWaitingQueueText() {
        StringBuilder s = new StringBuilder();
        s.append("VIP QUEUE\n").append(vipQueue.toDisplayString());
        s.append("\n\nNORMAL QUEUE\n").append(normalQueue.toDisplayString());
        return s.toString();
    }

    public String getTellerStatusText() {
        StringBuilder s = new StringBuilder();
        for (Teller teller : tellers) s.append(teller.toString()).append("\n");
        return s.toString();
    }

    public String getHistoryText()  {
        return history.toDisplayString();
    }
}

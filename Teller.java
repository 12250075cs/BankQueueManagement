// This class represents one teller counter and the customer currently being served.
public class Teller {
    private final String name;
    private Customer currentCustomer;

    public Teller(String name) {
        this.name = name;
    }

    public String getName()  {
        return name;
    }
    public Customer getCurrentCustomer()  {
        return currentCustomer;
    }
    public boolean isAvailable()  {
        return currentCustomer == null;
    }

    public void assign(Customer customer) { currentCustomer = customer; }
    public Customer release() {
        Customer finished = currentCustomer;
        currentCustomer = null;
        return finished;
    }

    public String toString()  {
        return name + ": " + (isAvailable() ? "Available" : currentCustomer.getTicketNumber()
                + " (" + currentCustomer.getName() + ")");
    }
}

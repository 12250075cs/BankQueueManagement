// This class stores the information and current status of one bank customer.
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Customer {
    private final String ticketNumber;
    private final String name;
    private final String serviceType;
    private final Priority priority;
    private final LocalDateTime arrivalTime;
    private String status;
    private String tellerName;
    private LocalDateTime serviceStart;
    private LocalDateTime serviceEnd;

    public enum Priority {
        VIP, NORMAL
    }

    public Customer(String ticketNumber, String name, String serviceType, Priority priority) {
        this.ticketNumber = ticketNumber;
        this.name = name;
        this.serviceType = serviceType;
        this.priority = priority;
        this.arrivalTime = LocalDateTime.now();
        this.status = "Waiting";
        this.tellerName = "-";
    }

    public String getTicketNumber()  {
        return ticketNumber;
    }
    public String getName()  {
        return name;
    }
    public String getServiceType()  {
        return serviceType;
    }
    public Priority getPriority()  {
        return priority;
    }
    public LocalDateTime getArrivalTime()  {
        return arrivalTime;
    }
    public String getStatus()  {
        return status;
    }
    public String getTellerName()  {
        return tellerName;
    }
    public LocalDateTime getServiceStart()  {
        return serviceStart;
    }
    public LocalDateTime getServiceEnd()  {
        return serviceEnd;
    }

    public void startService(String teller) {
        status = "In Service";
        tellerName = teller;
        serviceStart = LocalDateTime.now();
    }

    public void completeService() {
        status = "Completed";
        serviceEnd = LocalDateTime.now();
    }

    public void cancel() { status = "Cancelled"; }

    public long getServiceDurationSeconds() {
        if (serviceStart == null || serviceEnd == null) return 0;
        return java.time.Duration.between(serviceStart, serviceEnd).getSeconds();
    }

    public String getArrivalTimeText()  {
        return arrivalTime.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public String toString()  {
        return ticketNumber + " | " + name + " | " + priority + " | " + serviceType
                + " | " + status + " | " + tellerName;
    }
}

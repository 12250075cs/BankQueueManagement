public class BankQueueTests {
  static int pass=0, fail=0;
  static void check(String n, boolean ok){ System.out.println((ok?"PASS ":"FAIL ")+n); if(ok)pass++; else fail++; }
  public static void main(String[] a){
    BankQueueManager m=new BankQueueManager();
    Customer n1=m.registerCustomer("Tashi","Deposit",Customer.Priority.NORMAL);
    Customer n2=m.registerCustomer("Dema","Loan Enquiry",Customer.Priority.NORMAL);
    Customer v1=m.registerCustomer("Karma","Withdrawal",Customer.Priority.VIP);
    check("Ticket format N001/N002/V003", n1.getTicketNumber().equals("N001")&&n2.getTicketNumber().equals("N002")&&v1.getTicketNumber().equals("V003"));
    check("Waiting count = 3", m.getWaitingCount()==3);
    check("VIP served before earlier Normal", m.callNextCustomer()==v1);
    check("FIFO within Normal (N001 next)", m.callNextCustomer()==n1);
    check("FIFO within Normal (N002 next)", m.callNextCustomer()==n2);
    Customer n3=m.registerCustomer("Pema","Other",Customer.Priority.NORMAL);
    check("No teller free -> returns null", m.callNextCustomer()==null && m.getWaitingCount()==1);
    check("Complete service on Teller 1", m.completeService("Teller 1")==v1 && "Completed".equals(v1.getStatus()));
    check("Freed teller takes N003", m.callNextCustomer()==n3);
    m.completeService("Teller 2"); m.completeService("Teller 3"); check("Complete on idle teller -> null", m.completeService("Teller 2")==null);
    Customer n4=m.registerCustomer("Sonam","Deposit",Customer.Priority.NORMAL);
    Customer n5=m.registerCustomer("Yeshey","Deposit",Customer.Priority.NORMAL);
    Customer n6=m.registerCustomer("Choki","Deposit",Customer.Priority.NORMAL);
    check("Cancel middle waiting customer", m.cancelWaitingCustomer(n5.getTicketNumber().toLowerCase()) && "Cancelled".equals(n5.getStatus()));
    check("Cancelled ticket no longer active", m.searchActiveCustomer(n5.getTicketNumber())==null);
    check("Cancelled ticket in history", m.searchHistory(n5.getTicketNumber())==n5);
    check("Search by name finds waiting customer (case-insensitive)", m.searchCustomerByName("choki")==n6);
    check("Search by name finds cancelled customer in history", m.searchCustomerByName("yeshey")==n5);
    check("Search by name rejects blank input", m.searchCustomerByName("   ")==null);
    check("Cancel unknown ticket -> false", !m.cancelWaitingCustomer("X999"));
    BankQueueManager nameCancelManager = new BankQueueManager();
    Customer nameCancel = nameCancelManager.registerCustomer("Chimi", "Deposit", Customer.Priority.NORMAL);
    check("Cancel waiting customer by name (case-insensitive)",
          nameCancelManager.cancelWaitingCustomer("chimi") && "Cancelled".equals(nameCancel.getStatus()));
    check("Name-cancelled customer moves to history",
          nameCancelManager.searchCustomerByName("Chimi") == nameCancel);
    check("Search is case-insensitive", m.searchActiveCustomer(n6.getTicketNumber().toLowerCase())==n6);
    boolean thrown=false; try{ m.registerCustomer("   ","Deposit",Customer.Priority.NORMAL);}catch(IllegalArgumentException e){thrown=true;}
    check("Blank name rejected", thrown);
    CustomerQueue q=new CustomerQueue();
    check("Dequeue on empty -> null", q.dequeue()==null && q.peek()==null && q.isEmpty());
    Customer c1=new Customer("A1","a","s",Customer.Priority.NORMAL),c2=new Customer("A2","b","s",Customer.Priority.NORMAL),c3=new Customer("A3","c","s",Customer.Priority.NORMAL);
    q.enqueue(c1);q.enqueue(c2);q.enqueue(c3);
    check("Remove tail keeps rear valid", q.removeByTicket("A3")); q.enqueue(c3);
    check("Enqueue after tail removal appends", q.dequeue()==c1 && q.dequeue()==c2 && q.dequeue()==c3 && q.isEmpty());
    System.out.println("TOTAL pass="+pass+" fail="+fail);
  }
}

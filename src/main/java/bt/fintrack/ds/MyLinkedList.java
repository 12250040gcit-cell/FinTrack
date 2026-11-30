package bt.fintrack.ds;
import java.util.ArrayList; import java.util.List; import bt.fintrack.model.Transaction;
/** Simple singly linked list implemented for the ADS project. */
public class MyLinkedList {
  private static class Node { Transaction value; Node next; Node(Transaction v){value=v;} }
  private Node head; private int size;
  public void add(Transaction t){Node n=new Node(t); if(head==null)head=n;else{Node c=head;while(c.next!=null)c=c.next;c.next=n;}size++;}
  public boolean removeById(int id){Node prev=null,c=head;while(c!=null){if(c.value.getId()==id){if(prev==null)head=c.next;else prev.next=c.next;size--;return true;}prev=c;c=c.next;}return false;}
  public Transaction findById(int id){for(Node c=head;c!=null;c=c.next)if(c.value.getId()==id)return c.value;return null;}
  public List<Transaction> toList(){List<Transaction> out=new ArrayList<>();for(Node c=head;c!=null;c=c.next)out.add(c.value);return out;}
  public int size(){return size;} public void clear(){head=null;size=0;}
}

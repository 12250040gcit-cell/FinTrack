public class MyList {
    class Node {
        Transaction data;
        Node next;
        Node(Transaction data) { this.data = data; }
    }

    Node head = null;
    Node tail = null;
    int size = 0;

    public void add(Transaction t) {
        Node n = new Node(t);
        if (head == null) {
            head = n;
            tail = n;
        } else {
            tail.next = n;
            tail = n;
        }
        size++;
    }

    public Transaction find(int id) {
        Node cur = head;
        while (cur != null) {
            if (cur.data.id == id) return cur.data;
            cur = cur.next;
        }
        return null;
    }

    public boolean remove(int id) {
        if (head == null) return false;
        if (head.data.id == id) {
            head = head.next;
            if (head == null) tail = null;
            size--;
            return true;
        }
        Node cur = head;
        while (cur.next != null) {
            if (cur.next.data.id == id) {
                if (cur.next == tail) tail = cur;
                cur.next = cur.next.next;
                size--;
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    // copy to an array so we can sort and binary search
    public Transaction[] toArray() {
        Transaction[] arr = new Transaction[size];
        Node cur = head;
        int i = 0;
        while (cur != null) {
            arr[i++] = cur.data;
            cur = cur.next;
        }
        return arr;
    }
}

package bt.fintrack.ds;
import java.util.ArrayList;import java.util.List;
/** Max heap for ranking category spending from highest to lowest. */
public class MaxHeap {
  public static class Item {public String category;public double amount;public Item(String c,double a){category=c;amount=a;}}
  private final List<Item> heap=new ArrayList<>();
  public void add(String c,double a){heap.add(new Item(c,a));int i=heap.size()-1;while(i>0){int p=(i-1)/2;if(heap.get(p).amount>=heap.get(i).amount)break;swap(p,i);i=p;}}
  public Item removeMax(){if(heap.isEmpty())return null;Item top=heap.get(0),last=heap.remove(heap.size()-1);if(!heap.isEmpty()){heap.set(0,last);int i=0;while(true){int l=i*2+1,r=l+1,b=i;if(l<heap.size()&&heap.get(l).amount>heap.get(b).amount)b=l;if(r<heap.size()&&heap.get(r).amount>heap.get(b).amount)b=r;if(b==i)break;swap(i,b);i=b;}}return top;}
  private void swap(int a,int b){Item t=heap.get(a);heap.set(a,heap.get(b));heap.set(b,t);}public boolean isEmpty(){return heap.isEmpty();}
}

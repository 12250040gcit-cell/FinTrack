package bt.fintrack.ds;
/** Small separate-chaining hash table for category totals (no HashMap used). */
public class CategoryHashTable {
  private static class Entry {String key;double value;Entry next;Entry(String k,double v,Entry n){key=k;value=v;next=n;}}
  private final Entry[] buckets=new Entry[31];
  private int index(String key){return (key.hashCode()&0x7fffffff)%buckets.length;}
  public void add(String key,double amount){int i=index(key);for(Entry e=buckets[i];e!=null;e=e.next)if(e.key.equals(key)){e.value+=amount;return;}buckets[i]=new Entry(key,amount,buckets[i]);}
  public double get(String key){for(Entry e=buckets[index(key)];e!=null;e=e.next)if(e.key.equals(key))return e.value;return 0;}
  public String[] keys(){int n=0;for(Entry b:buckets)for(Entry e=b;e!=null;e=e.next)n++;String[] a=new String[n];int p=0;for(Entry b:buckets)for(Entry e=b;e!=null;e=e.next)a[p++]=e.key;return a;}
}

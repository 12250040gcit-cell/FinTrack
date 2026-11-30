package bt.fintrack.ds;
import java.util.ArrayList;import java.util.List;import bt.fintrack.model.Transaction;
/** From-scratch sorting and binary search examples for demonstration. */
public final class TransactionAlgorithms {
 private TransactionAlgorithms(){}
 public static List<Transaction> mergeSortByDate(List<Transaction> input){if(input.size()<2)return new ArrayList<>(input);int mid=input.size()/2;return merge(mergeSortByDate(input.subList(0,mid)),mergeSortByDate(input.subList(mid,input.size())));}
 private static List<Transaction> merge(List<Transaction>a,List<Transaction>b){List<Transaction>o=new ArrayList<>();int i=0,j=0;while(i<a.size()&&j<b.size()){if(a.get(i).getDate().compareTo(b.get(j).getDate())>=0)o.add(a.get(i++));else o.add(b.get(j++));}while(i<a.size())o.add(a.get(i++));while(j<b.size())o.add(b.get(j++));return o;}
 public static void quickSortByAmount(List<Transaction>a,int low,int high){if(low>=high)return;int p=partition(a,low,high);quickSortByAmount(a,low,p-1);quickSortByAmount(a,p+1,high);}
 private static int partition(List<Transaction>a,int low,int high){double pivot=a.get(high).getAmount();int i=low-1;for(int j=low;j<high;j++)if(a.get(j).getAmount()<=pivot){i++;Transaction t=a.get(i);a.set(i,a.get(j));a.set(j,t);}Transaction t=a.get(i+1);a.set(i+1,a.get(high));a.set(high,t);return i+1;}
 public static int binarySearchId(List<Transaction> sortedById,int id){int l=0,r=sortedById.size()-1;while(l<=r){int m=l+(r-l)/2,got=sortedById.get(m).getId();if(got==id)return m;if(got<id)l=m+1;else r=m-1;}return -1;}
}
